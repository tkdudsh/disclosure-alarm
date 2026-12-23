package io.github.tkdudsh.disclosure_server.document;

import io.github.tkdudsh.disclosure_server.client.DartApiException;
import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Why: DART와 DB는 가짜를 쓰고, 저장 폴더는 테스트가 끝나면 지워지는 임시 폴더를 쓴다
class DocumentServiceTest {

    private static final String RCEPT_NO = "20261222000001";

    @TempDir Path cacheDir;

    private final DartClient dartClient = mock(DartClient.class);
    private final DisclosureRepository disclosureRepository = mock(DisclosureRepository.class);

    @BeforeEach
    void 공시가_DB에_있다() {
        when(disclosureRepository.existsById(RCEPT_NO)).thenReturn(true);
    }

    private DocumentService service() {
        return new DocumentService(dartClient, disclosureRepository, cacheDir);
    }

    @Test
    void 한_번_정리하면_DART를_다시_부르지_않는다() {
        when(dartClient.downloadDocument(RCEPT_NO))
                .thenReturn(Map.of(RCEPT_NO + ".xml", "<DOCUMENT><BODY><P>본문</P></BODY></DOCUMENT>"));

        String first = service().html(RCEPT_NO);
        String second = service().html(RCEPT_NO);   // Why: 새 객체(서버 재시작)여도 파일에서 읽어야 한다

        assertThat(first).contains("본문");
        assertThat(second).isEqualTo(first);
        verify(dartClient, times(1)).downloadDocument(RCEPT_NO);
    }

    private void assertFails(String rceptNo, DocumentError error) {
        assertThatThrownBy(() -> service().html(rceptNo))
                .isInstanceOfSatisfying(DocumentException.class,
                        e -> assertThat(e.getError()).isEqualTo(error));
    }

    @Test
    void DART_오류를_구분해서_알려주고_저장하지_않는다() {
        when(dartClient.downloadDocument(RCEPT_NO))
                .thenThrow(new DartApiException("없음", "013"))
                .thenThrow(new DartApiException("파일 없음", "014"))
                .thenThrow(new DartApiException("한도 초과", "020"))
                .thenThrow(new DartApiException("상태 없음", null));

        assertFails(RCEPT_NO, DocumentError.DART_NO_DATA);
        assertFails(RCEPT_NO, DocumentError.DART_NO_FILE);
        assertFails(RCEPT_NO, DocumentError.DART_ERROR);
        assertFails(RCEPT_NO, DocumentError.DART_ERROR);
        assertThat(cacheDir).isEmptyDirectory();
    }

    @Test
    void DB에_없거나_이상한_번호는_DART를_부르지_않는다() {
        assertFails("99999999999999", DocumentError.DISCLOSURE_NOT_FOUND);
        assertFails("../../secret", DocumentError.DISCLOSURE_NOT_FOUND);
        verifyNoInteractions(dartClient);
    }
}

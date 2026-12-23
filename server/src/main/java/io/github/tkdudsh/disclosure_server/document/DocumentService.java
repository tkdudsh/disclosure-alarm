package io.github.tkdudsh.disclosure_server.document;

import io.github.tkdudsh.disclosure_server.client.DartApiException;
import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.regex.Pattern;

// Why: DART를 부르는 동안 DB 연결을 붙잡지 않도록 AppQueryService(@Transactional)와 분리한다
@Slf4j
@Service
public class DocumentService {

    private static final Pattern RCEPT_NO = Pattern.compile("\\d{14}");
    // Why: 정리 규칙을 바꾸면 이 번호를 올린다. 예전 규칙으로 만든 파일을 다시 쓰지 않게 된다
    private static final String CACHE_VERSION = "v1";

    private final DartClient dartClient;
    private final DisclosureRepository disclosureRepository;
    private final Path cacheDir;

    @Autowired
    public DocumentService(DartClient dartClient, DisclosureRepository disclosureRepository,
                           @Value("${app.document-cache-dir:document-cache}") String cacheDir) {
        this(dartClient, disclosureRepository, Path.of(cacheDir));
    }

    // Why: 테스트에서 임시 폴더를 넣는다
    DocumentService(DartClient dartClient, DisclosureRepository disclosureRepository, Path cacheDir) {
        this.dartClient = dartClient;
        this.disclosureRepository = disclosureRepository;
        this.cacheDir = cacheDir.resolve(CACHE_VERSION);
    }

    public String html(String rceptNo) {
        // Why: 번호가 파일 이름이 되므로 숫자 14자리만 받는다. 우리 DB에 없는 번호로 DART 호출 한도를 쓰지도 않는다
        if (!RCEPT_NO.matcher(rceptNo).matches() || !disclosureRepository.existsById(rceptNo)) {
            throw new DocumentException(DocumentError.DISCLOSURE_NOT_FOUND);
        }
        Path file = cacheDir.resolve(rceptNo + ".html");
        if (Files.exists(file)) {
            try {
                return Files.readString(file, StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        String html = DocumentHtmlConverter.convert(rceptNo, download(rceptNo));
        save(file, html);
        return html;
    }

    private Map<String, String> download(String rceptNo) {
        Map<String, String> files;
        try {
            files = dartClient.downloadDocument(rceptNo);
        } catch (DartApiException e) {
            DocumentError error = switch (String.valueOf(e.getStatus())) {
                case "013" -> DocumentError.DART_NO_DATA;
                case "014" -> DocumentError.DART_NO_FILE;
                default -> DocumentError.DART_ERROR;
            };
            log.warn("원문 받기 실패: {} (DART 상태 {})", rceptNo, e.getStatus());
            throw new DocumentException(error);
        } catch (RestClientException e) {
            // Why: 통신 오류 메시지에는 요청 주소(키 포함)가 섞일 수 있다. 오류 종류만 남긴다
            log.warn("원문 받기 실패: {} ({})", rceptNo, e.getClass().getSimpleName());
            throw new DocumentException(DocumentError.DART_ERROR);
        }
        if (files.isEmpty()) {
            throw new DocumentException(DocumentError.DART_NO_FILE);
        }
        return files;
    }

    // Why: 임시 파일에 다 쓴 뒤 이름을 바꾼다. 쓰다 만 파일이 다음 요청에 나가지 않는다
    // Why: 저장에 실패해도 사용자는 원문을 볼 수 있어야 하므로 경고만 남긴다
    private void save(Path file, String html) {
        try {
            Files.createDirectories(cacheDir);
            Path temp = Files.createTempFile(cacheDir, "tmp", ".html");
            Files.writeString(temp, html, StandardCharsets.UTF_8);
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            log.warn("원문 저장 실패: {} ({})", file.getFileName(), e.getClass().getSimpleName());
        }
    }
}

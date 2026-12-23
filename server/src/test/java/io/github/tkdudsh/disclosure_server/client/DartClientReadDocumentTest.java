package io.github.tkdudsh.disclosure_server.client;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Why: DART를 부르지 않고 "받은 bytes를 읽는 부분"만 확인한다
class DartClientReadDocumentTest {

    @Test
    void zip이면_UTF8로_읽는다() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(bytes)) {
            zip.putNextEntry(new ZipEntry("a.xml"));
            zip.write("한글".getBytes(StandardCharsets.UTF_8));
        }

        assertThat(DartClient.readDocument(bytes.toByteArray())).containsEntry("a.xml", "한글");
    }

    @Test
    void 오류_XML이면_상태_코드를_담아_던진다() {
        for (String status : new String[]{"013", "014"}) {
            byte[] body = ("<result><status>" + status + "</status></result>").getBytes(StandardCharsets.UTF_8);

            assertThatThrownBy(() -> DartClient.readDocument(body))
                    .isInstanceOfSatisfying(DartApiException.class,
                            e -> assertThat(e.getStatus()).isEqualTo(status));
        }
    }
}

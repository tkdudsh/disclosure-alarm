package io.github.tkdudsh.disclosure_server.client;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DartClientDocumentTest {

    @Test
    void 오류_XML에서_상태코드를_꺼낸다() {
        String xml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><result><status>014</status>"
                + "<message>파일이 존재하지 않습니다.</message></result>";
        assertThat(DartClient.errorStatus(xml)).isEqualTo("014");
    }

    @Test
    void 상태코드가_없으면_null() {
        assertThat(DartClient.errorStatus("<html>점검 중</html>")).isNull();
    }
}
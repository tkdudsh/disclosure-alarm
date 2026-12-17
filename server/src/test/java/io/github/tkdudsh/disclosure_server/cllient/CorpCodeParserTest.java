package io.github.tkdudsh.disclosure_server.cllient;

import io.github.tkdudsh.disclosure_server.client.CorpCodeParser;
import io.github.tkdudsh.disclosure_server.client.dto.CorpCodeRow;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CorpCodeParserTest {

    // Why: 실제 파일과 같은 모양으로 상장사 1개, 비상장사 1개를 넣는다
    private static final String XML = """
            <?xml version="1.0" encoding="UTF-8"?>
            <result>
              <list>
                <corp_code>00126380</corp_code>
                <corp_name>삼성전자</corp_name>
                <corp_eng_name>SAMSUNG ELECTRONICS CO,.LTD</corp_eng_name>
                <stock_code>005930</stock_code>
                <modify_date>20250101</modify_date>
              </list>
              <list>
                <corp_code>00434003</corp_code>
                <corp_name>다코</corp_name>
                <corp_eng_name>Daco corporation</corp_eng_name>
                <stock_code> </stock_code>
                <modify_date>20170630</modify_date>
              </list>
            </result>
            """;

    @Test
    void 회사_두_개를_읽는다() throws IOException {
        List<CorpCodeRow> rows = CorpCodeParser.parse(zip(XML));

        assertThat(rows).hasSize(2);
        assertThat(rows.get(0).corpCode()).isEqualTo("00126380");
        assertThat(rows.get(0).corpName()).isEqualTo("삼성전자");
        assertThat(rows.get(0).stockCode()).isEqualTo("005930");
    }

    @Test
    void 종목코드가_공백이면_비상장이다() throws IOException {
        List<CorpCodeRow> rows = CorpCodeParser.parse(zip(XML));

        assertThat(rows.get(0).isListed()).isTrue();
        assertThat(rows.get(1).isListed()).isFalse();
    }

    @Test
    void zip이_아니면_오류() {
        byte[] notZip = "<result><status>010</status></result>".getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> CorpCodeParser.parse(notZip))
                .isInstanceOf(IllegalStateException.class);
    }

    // Why: 글자를 CORPCODE.xml 파일 하나가 든 zip으로 만든다 (DART가 주는 것과 같은 모양)
    private byte[] zip(String xml) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (ZipOutputStream zip = new ZipOutputStream(out)) {
            zip.putNextEntry(new ZipEntry("CORPCODE.xml"));
            zip.write(xml.getBytes(StandardCharsets.UTF_8));
            zip.closeEntry();
        }
        return out.toByteArray();
    }
}
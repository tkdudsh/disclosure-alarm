package io.github.tkdudsh.disclosure_server.document;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// Why: DART를 부르지 않고, 원문과 같은 모양의 가짜 글자로 정리 규칙을 확인한다
class DocumentHtmlConverterTest {

    private static final String RCEPT_NO = "20261222000001";

    // Why: DART 전용 XML. TITLE, TE, TU는 브라우저가 모르는 태그다
    private static final String DART_XML = """
            <?xml version="1.0" encoding="utf-8"?>
            <DOCUMENT><DOCUMENT-NAME>사업보고서</DOCUMENT-NAME>
            <SUMMARY><EXTRACTION>숨길정보</EXTRACTION></SUMMARY>
            <BODY><SECTION-1><TITLE>1. 회사의 개요</TITLE>
            <P>본문 & 설명</P>
            <TABLE><TBODY><TR><TH COLSPAN="2">머리</TH></TR>
            <TR><TE>항목칸</TE><TU ROWSPAN="1">값칸</TU></TR></TBODY></TABLE>
            <IMAGE><IMG>그림파일.jpg</IMG></IMAGE><PGBRK/>
            </SECTION-1></BODY></DOCUMENT>
            """;

    // Why: 거래소 공시는 HTML이고 euc-kr이라고 적혀 있지만 글자는 UTF-8이다
    private static final String KRX_HTML = """
            <html><head><meta http-equiv="Content-Type" content="text/html; charset=euc-kr">
            <style>td{width:900px}</style><title>배당</title></head>
            <body onload="x()"><script>alert(1)</script>
            <table style="width:900px"><tr><td onclick="x()"><a href="javascript:x()">배당기준일</a></td></tr></table>
            </body></html>
            """;

    private static Document convert(Map<String, String> files) {
        return Jsoup.parse(DocumentHtmlConverter.convert(RCEPT_NO, files));
    }

    @Test
    void 휴대폰용_머리말을_넣고_charset은_UTF8() {
        Document page = convert(Map.of(RCEPT_NO + ".xml", KRX_HTML));

        assertThat(page.selectFirst("meta[name=viewport]").attr("content")).contains("width=device-width");
        assertThat(page.selectFirst("meta[charset]").attr("charset")).isEqualToIgnoringCase("utf-8");
        assertThat(page.outerHtml()).doesNotContainIgnoringCase("euc-kr");
        assertThat(page.selectFirst("style").data()).contains("font-size: 16px", "overflow-x: auto");
    }

    @Test
    void DART_XML의_제목과_표_칸을_살린다() {
        Document page = convert(Map.of(RCEPT_NO + ".xml", DART_XML));

        assertThat(page.select("h3").text()).isEqualTo("1. 회사의 개요");
        assertThat(page.select("div.table-scroll > table td").eachText()).containsExactly("항목칸", "값칸");
        assertThat(page.selectFirst("th").attr("colspan")).isEqualTo("2");
        assertThat(page.body().text()).contains("본문 & 설명").doesNotContain("숨길정보", "그림파일");
    }

    @Test
    void 스크립트와_원래_스타일은_지운다() {
        Document page = convert(Map.of(RCEPT_NO + ".xml", KRX_HTML));

        assertThat(page.select("script, a[href], [onclick], [onload], [style]")).isEmpty();
        assertThat(page.body().text()).isEqualTo("배당기준일");
    }

    @Test
    void 본문_파일을_첨부보다_먼저_보여준다() {
        Map<String, String> files = new LinkedHashMap<>();
        files.put(RCEPT_NO + "_00760.xml", "<DOCUMENT><BODY><P>첨부</P></BODY></DOCUMENT>");
        files.put(RCEPT_NO + ".xml", "<DOCUMENT><BODY><P>본문</P></BODY></DOCUMENT>");

        assertThat(convert(files).select("p").eachText()).containsExactly("본문", "첨부");
    }
}

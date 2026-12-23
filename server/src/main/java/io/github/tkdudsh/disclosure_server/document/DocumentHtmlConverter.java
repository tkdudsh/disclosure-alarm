package io.github.tkdudsh.disclosure_server.document;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.parser.Parser;
import org.jsoup.safety.Safelist;

import java.util.Comparator;
import java.util.Map;
import java.util.regex.Pattern;

// Why: DART 원문(전용 XML 또는 HTML)을 휴대폰 웹뷰에서 읽을 수 있는 HTML 한 장으로 바꾼다
public final class DocumentHtmlConverter {

    private DocumentHtmlConverter() { }   // Why: 기능만 모아 둔 클래스라 객체를 만들지 않는다

    private static final Pattern HTML_DOCUMENT = Pattern.compile("<html[\\s>]", Pattern.CASE_INSENSITIVE);

    // Why: 외부에서 온 글이라 "허용한 것만 남기기"로 정리한다. 스크립트·링크·원래 스타일은 모두 빠진다
    private static final Safelist ALLOWED = Safelist.none()
            .addTags("div", "p", "br", "span", "h1", "h2", "h3", "h4", "h5", "h6",
                    "b", "strong", "i", "em", "u", "sup", "sub", "ul", "ol", "li",
                    "table", "caption", "colgroup", "col", "thead", "tbody", "tfoot", "tr", "th", "td")
            .addAttributes("th", "colspan", "rowspan")
            .addAttributes("td", "colspan", "rowspan");

    // Why: keep-all은 한글 단어가 중간에서 끊기지 않게 한다. 넓은 표는 칸이 찌그러지는 대신 옆으로 밀어 본다
    private static final String PAGE = """
            <!doctype html>
            <html lang="ko">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <meta http-equiv="Content-Security-Policy" content="default-src 'none'; style-src 'unsafe-inline'">
            <style>
            body { margin: 0; padding: 12px; font-size: 16px; line-height: 1.6; word-break: keep-all; overflow-wrap: break-word; }
            h1, h2, h3, h4 { font-size: 18px; line-height: 1.4; }
            .table-scroll { overflow-x: auto; -webkit-overflow-scrolling: touch; margin: 8px 0; }
            table { border-collapse: collapse; min-width: 100%%; font-size: 14px; }
            th, td { border: 1px solid #ccc; padding: 4px 8px; vertical-align: top; }
            </style>
            </head>
            <body>
            %s
            </body>
            </html>
            """;

    public static String convert(String rceptNo, Map<String, String> files) {
        // Why: 첨부(감사보고서 등)는 파일 이름에 _번호가 더 붙는다. 본문을 맨 앞에 둔다
        String mainName = rceptNo + ".xml";
        StringBuilder body = new StringBuilder();
        files.entrySet().stream()
                .sorted(Comparator.comparing((Map.Entry<String, String> f) -> !f.getKey().equals(mainName)))
                .forEach(f -> body.append("<div>").append(clean(f.getValue())).append("</div>\n"));
        return PAGE.formatted(body);
    }

    private static String clean(String source) {
        String bodyHtml = HTML_DOCUMENT.matcher(source).find()
                ? Jsoup.parse(source).body().html()
                : fromDartXml(source);

        Document safe = Jsoup.parseBodyFragment(Jsoup.clean(bodyHtml, ALLOWED));
        // Why: 표 안의 표까지 감싸면 스크롤이 겹친다. 바깥 표만 감싼다
        for (Element table : safe.select("table")) {
            if (table.parents().stream().noneMatch(p -> p.normalName().equals("table"))) {
                table.wrap("<div class=\"table-scroll\"></div>");
            }
        }
        return safe.body().html();
    }

    // Why: HTML 파서는 모르는 태그(TE, TU)를 표 밖으로 밀어낸다. XML로 읽어 아는 태그로 바꾼 뒤 넘긴다
    private static String fromDartXml(String source) {
        Document xml = Jsoup.parse(source, "", Parser.xmlParser());
        xml.outputSettings().syntax(Document.OutputSettings.Syntax.html).prettyPrint(false);
        // Why: 문서 정보와 그림 파일 이름은 본문이 아니다
        xml.select("summary, extraction, image, img, script, style").remove();
        xml.select("title").forEach(e -> e.tagName("h3"));
        xml.select("te, tu").forEach(e -> e.tagName("td"));
        Element body = xml.selectFirst("body");
        return body != null ? body.html() : xml.html();
    }
}

package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;   // 2-6f
import org.jsoup.Jsoup;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.util.LinkedHashMap;
import java.util.List;                                          // 2-6f
import java.util.Map;

// 2-6f: 공시 원문의 표를 "항목 이름 → 값"으로 바꾼다
// Why: 상세 API와 같은 모양(Map)으로 만들면 DetailItem과 처리기를 그대로 쓴다
public final class DocumentTable {

    private DocumentTable() { }   // Why: 기능만 모아 둔 클래스라 객체를 만들지 않는다

    // 2-6f: 원문을 받아 표를 읽고, 서비스가 찾을 수 있게 rcept_no를 넣은 줄 하나를 돌려준다
    // Why: 두 배당 처리기가 같은 방법으로 원문을 읽는다. 한 곳에 모아 둔다
    public static List<Map<String, String>> fetchRows(DartClient dartClient, String rceptNo) {
        Map<String, String> files = dartClient.fetchDocument(rceptNo);
        // 2-6f-4: 원문 없음. 빈 목록이면 서비스가 "접수번호를 못 찾음" → NO_DATA로 처리한다
        // Why: 아래 "1개가 아님" 검사보다 먼저 해야 한다. 아니면 0개가 FAILED로 잡힌다
        if (files.isEmpty()) {
            return List.of();
        }
        // Why: 배당 원문은 파일이 1개였다. 여러 개면 어느 파일인지 추측하지 않는다
        if (files.size() != 1) {
            throw new IllegalStateException("원문 파일이 1개가 아님: " + files.keySet());
        }
        Map<String, String> fields = new LinkedHashMap<>(parse(files.values().iterator().next()));
        fields.put("rcept_no", rceptNo);   // Why: 서비스는 접수번호로 내 줄을 찾는다 (상세 API와 같은 규칙)
        return List.of(fields);
    }

    public static Map<String, String> parse(String html) {
        Map<String, String> fields = new LinkedHashMap<>();
        String spanLabel = null;   // Why: rowspan으로 아래 줄에 물려줄 항목 이름
        int spanLeft = 0;          // Why: 그 이름을 물려받을 줄이 몇 개 남았나

        for (Element row : Jsoup.parse(html).select("table tr")) {
            Elements cells = row.select("> td");
            if (cells.isEmpty()) {
                continue;
            }
            String value = cells.last().text().trim();

            if (spanLeft > 0) {
                // Why: 위 줄의 항목 이름을 물려받는 줄. 첫 칸이 "보통주식" 같은 작은 이름이다
                put(fields, spanLabel + "|" + cells.first().text().trim(), value);
                spanLeft--;
                continue;
            }
            if (cells.size() < 2) {
                continue;   // Why: 칸이 하나뿐인 줄은 긴 문장이나 제목이다. 읽지 않는다
            }

            Element first = cells.first();
            String label = label(first.text());
            int rowspan = rowspan(first);
            if (rowspan > 1 && cells.size() >= 3) {
                // Why: "1주당 배당금 | 보통주식 | 150" 처럼 항목이 여러 줄에 걸친다
                spanLabel = label;
                spanLeft = rowspan - 1;
                put(fields, label + "|" + cells.get(1).text().trim(), value);
            } else {
                put(fields, label, value);
            }
        }
        return fields;
    }

    // Why: "6. 배당기준일", "- 차등배당 여부"에서 앞의 번호·줄표를 뗀다. 번호가 바뀌어도 키는 같다
    static String label(String text) {
        return text.trim().replaceFirst("^(\\d+\\.|-)\\s*", "").trim();
    }

    private static int rowspan(Element cell) {
        String attr = cell.attr("rowspan");
        return attr.isBlank() ? 1 : Integer.parseInt(attr.trim());
    }

    // Why: 같은 이름이 두 번 나오면 처음 것을 남긴다 (뒤는 보통 세부 항목이다)
    private static void put(Map<String, String> fields, String key, String value) {
        fields.putIfAbsent(key, value);
    }
}
package io.github.tkdudsh.disclosure_server.detail;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DocumentTableTest {

    // Why: 실제 원문(20261221900161)의 표 모양 그대로. span·style은 줄였다
    private static final String HTML = """
            <table><tbody>
            <tr><td colspan="2"><span>1. 배당구분</span></td><td><span>결산배당</span></td></tr>
            <tr><td colspan="2"><span>2. 배당종류</span></td><td><span>현금배당</span></td></tr>
            <tr><td rowspan="2"><span>3. 1주당 배당금(원)</span></td><td><span>보통주식</span></td><td><span>150</span></td></tr>
            <tr><td><span>종류주식</span></td><td><span>-</span></td></tr>
            <tr><td colspan="2"><span>- 차등배당 여부</span></td><td><span>미해당</span></td></tr>
            <tr><td rowspan="2"><span>4. 시가배당률(%)</span></td><td><span>보통주식</span></td><td><span>1.4</span></td></tr>
            <tr><td><span>종류주식</span></td><td><span>-</span></td></tr>
            <tr><td colspan="2"><span>6. 배당기준일</span></td><td><span>2026-12-31</span></td></tr>
            <tr><td colspan="2"><span>7. 배당금지급 예정일자</span></td><td><span>-</span></td></tr>
            <tr><td colspan="3"><span>6. 기타 투자판단과 관련한 중요사항</span></td></tr>
            </tbody></table>
            """;

    @Test
    void 표를_항목이름_값으로_바꾼다() {
        Map<String, String> f = DocumentTable.parse(HTML);

        assertThat(f).containsEntry("배당구분", "결산배당")
                .containsEntry("1주당 배당금(원)|보통주식", "150")
                .containsEntry("1주당 배당금(원)|종류주식", "-")      // Why: 위 줄의 이름을 물려받았다
                .containsEntry("차등배당 여부", "미해당")                  // Why: 앞의 "- "를 뗐다
                .containsEntry("시가배당률(%)|보통주식", "1.4")
                .containsEntry("배당기준일", "2026-12-31")
                .containsEntry("배당금지급 예정일자", "-");
        // Why: 칸 하나짜리 줄(기타 투자판단)은 읽지 않는다
        assertThat(f.keySet()).noneMatch(k -> k.startsWith("기타 투자판단"));
    }
}
package io.github.tkdudsh.disclosure_server.explain;

import java.time.LocalDate;

// 2-8: 사용자에게 보여 줄 문장 한 묶음
public record Explanation(
        String title,       // 코윈로보틱스 배당
        String summary,     // 1주당 150원을 줘요
        String action,      // 12월 28일(월)까지 사야 받아요
        String caution,     // 있을 때만. 없으면 null
        LocalDate deadline  // Why: 할 일의 마감일. 정렬과 푸시 날짜에 쓴다. 할 일이 없거나 지났으면 null
) {
}
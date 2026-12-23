package io.github.tkdudsh.disclosure_server.controller.dto;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;

import java.time.LocalDate;

// Why: 목록 화면에 필요한 값만 담는다. 엔티티를 그대로 보내면 내부 값까지 노출된다
public record DisclosureSummaryResponse(
        String rceptNo,
        String stockCode,
        String corpName,
        LocalDate rceptDate,
        String reportName,
        Grade grade   // Why: all=true 목록에서 앱이 NOISE 공시를 흐리게 표시할 수 있게 보낸다
) {

    public static DisclosureSummaryResponse of(Disclosure d) {
        // Why: reportName은 분류용으로 다듬은 값이다. 화면에는 [기재정정]까지 남은 원문 제목을 보여 준다
        return new DisclosureSummaryResponse(d.getRceptNo(), d.getCompany().getStockCode(),
                d.getCompany().getCorpName(), d.getRceptDate(), d.getReportNameRaw(), d.getGrade());
    }
}

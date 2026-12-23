package io.github.tkdudsh.disclosure_server.controller.dto;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.explain.Explanation;

import java.time.LocalDate;
import java.util.List;

// Why: 상세 화면 한 번에 필요한 것(공시 정보 + 쉬운 설명 + 일정)을 한 응답에 담는다
public record DisclosureDetailResponse(
        String rceptNo,
        String stockCode,
        String corpName,
        LocalDate rceptDate,
        String reportName,
        Grade grade,
        String title,
        String summary,
        String action,
        String caution,
        LocalDate deadline,
        boolean detailed,      // Why: 알림 응답과 같은 뜻. false면 제목만으로 만든 설명이다
        List<ScheduleResponse> schedules,
        String dartUrl
) {

    public static DisclosureDetailResponse of(Disclosure d, Explanation x, boolean detailed,
                                              List<ScheduleResponse> schedules) {
        // Why: 목록과 같은 등급·보고서명을 써야 목록에서 눌러 들어왔을 때 어긋나지 않는다
        return new DisclosureDetailResponse(d.getRceptNo(), d.getCompany().getStockCode(),
                d.getCompany().getCorpName(), d.getRceptDate(), d.getReportNameRaw(), d.getGrade(),
                x.title(), x.summary(), x.action(), x.caution(), x.deadline(), detailed, schedules,
                AlertResponse.DART_VIEWER + d.getRceptNo());
    }
}

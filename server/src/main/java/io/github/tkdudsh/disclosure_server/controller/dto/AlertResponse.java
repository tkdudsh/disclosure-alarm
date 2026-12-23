package io.github.tkdudsh.disclosure_server.controller.dto;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.explain.Explanation;

import java.time.LocalDate;

// 2-9: 앱 알림 한 건. 문장(2-8)에 종목·원문 정보를 붙인다
public record AlertResponse(
        String rceptNo,
        String stockCode,
        String corpName,
        LocalDate rceptDate,
        Grade grade,          // Why: 앱에서 RISK는 빨간색처럼 색으로 구분한다
        String title,
        String summary,
        String action,
        String caution,
        LocalDate deadline,
        boolean detailed,     // Why: false면 제목만으로 만든 알림이다. 앱에서 "원문 보기"를 크게 보여 준다
        String dartUrl
) {

    // Why: 상세 응답도 같은 원문 주소를 만들도록 같은 패키지에서 쓸 수 있게 연다
    static final String DART_VIEWER = "https://dart.fss.or.kr/dsaf001/main.do?rcpNo=";

    public static AlertResponse of(Disclosure d, Grade grade, Explanation x, boolean detailed) {
        return new AlertResponse(d.getRceptNo(), d.getCompany().getStockCode(), d.getCompany().getCorpName(),
                d.getRceptDate(), grade, x.title(), x.summary(), x.action(), x.caution(), x.deadline(),
                detailed, DART_VIEWER + d.getRceptNo());
    }
}
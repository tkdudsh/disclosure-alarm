package io.github.tkdudsh.disclosure_server.entity;

// ScheduleKind.java
// Why: 일정 종류마다 알림 문구와 알림 날짜(시작일·D-1·당일)가 달라진다
public enum ScheduleKind {
    EFFECTIVE_DATE,     // 2-6c: 합병·분할이 실제로 이뤄지는 날
    RECORD_DATE,        // 기준일
    LAST_BUY_DAY,       // 매수 마감일 (계산값)
    EX_RIGHTS_DATE,     // 권리락·배당락일
    SUBSCRIPTION,       // 청약
    TRADING_HALT,       // 거래정지
    LAST_TRADING_DAY,   // 정지 전 마지막 거래일 (계산값)
    OBJECTION_NOTICE,   // 반대의사 통지
    APPRAISAL_RIGHT,    // 매수청구
    CONVERSION,         // 2-6d: 전환·교환 청구 기간. 이때부터 새 주식이 시장에 나올 수 있다
    MEETING,            // 주주총회
    TENDER_PERIOD,
    LISTING,            // 신주 상장
    PAYMENT             // 지급 (배당금 등)
}
package io.github.tkdudsh.disclosure_server.entity;


// 사건 종류. 새 종류가 생기면 여기에 한 줄만 추가한다.

public enum EventType {

    BONUS_ISSUE,
    RIGHTS_OFFERING,
    CAPITAL_REDUCTION,
    MERGER,
    SPLIT,
    STOCK_EXCHANGE,
    TENDER_OFFER,
    CONVERTIBLE_BOND,   // 2-6d: 전환사채
    EXCHANGEABLE_BOND,  // 2-6d: 교환사채
    BUSINESS_TRANSFER,  // 2-6d: 영업양도
    DIVIDEND
}
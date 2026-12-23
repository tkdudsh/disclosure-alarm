package io.github.tkdudsh.disclosure_server.calendar;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

// 2-7: 공시 날짜 → 사용자가 실제로 행동해야 하는 마감일
// Why: 보여 줄 때 계산한다. 휴장일 표를 고치면 저장된 일정도 바로 맞게 바뀐다
// 2-7b: 달력이 DB를 읽게 되어 Spring 부품으로 바꿨다
@Component
public class DeadlineRules {

    // Why: T+2 결제. 산 날부터 2거래일 뒤에 내 주식이 된다
    static final int SETTLEMENT_DAYS = 2;
    // Why: 아티스트컴퍼니 원문 "주식매수청구기간 종료일의 2영업일 전까지 당해 증권회사에 제출"
    static final int BROKER_APPRAISAL_DAYS = 2;
    // Why: 계산 중 거꾸로 걸어가는 날짜도 확인한 범위 안이어야 한다. 설 연휴+주말도 넉넉히 덮는다
    private static final int LOOKBACK_MARGIN_DAYS = 14;

    private final MarketCalendar calendar;

    public DeadlineRules(MarketCalendar calendar) {
        this.calendar = calendar;
    }

    /** 배당·유상증자 기준일 → 매수 마감일. 계산할 수 없으면 null */
    public LocalDate lastBuyDay(LocalDate recordDate) {
        if (!computable(recordDate)) {
            return null;
        }
        // Why: 기준일이 휴장일이면(12/31) 그 전 마지막 거래일까지 결제가 끝나야 한다
        return calendar.minusTradingDays(calendar.onOrBefore(recordDate), SETTLEMENT_DAYS);
    }

    /** 매수청구 기간 종료일 → 증권사 접수 마감(예상). 계산할 수 없으면 null */
    public LocalDate brokerAppraisalDeadline(LocalDate periodEnd) {
        if (!computable(periodEnd)) {
            return null;
        }
        // Why: 종료일이 휴장일이면 그 전 거래일부터 센다. 애매하면 이른 날짜 쪽이 안전하다
        return calendar.minusTradingDays(calendar.onOrBefore(periodEnd), BROKER_APPRAISAL_DAYS);
    }

    // Why: 범위 밖이면 계산하지 않는다. 앱은 "증권사 확인"으로 안내한다
    private boolean computable(LocalDate date) {
        return date != null
                && calendar.covers(date)
                && calendar.covers(date.minusDays(LOOKBACK_MARGIN_DAYS));
    }
}
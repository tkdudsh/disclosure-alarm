package io.github.tkdudsh.disclosure_server.calendar;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeadlineRulesTest {

    @Test
    void 연말_배당_매수마감은_12월_28일() {
        // Why: 실제 2026년 결산배당. 12/31 휴장 → 12/30 기준, 12/25 성탄절을 건너뛴다
        assertThat(DeadlineRules.lastBuyDay(LocalDate.of(2026, 12, 31)))
                .isEqualTo(LocalDate.of(2026, 12, 28));
    }

    @Test
    void 설_연휴를_건너뛴다() {
        // Why: 2/10(수) 기준일. 2/8·2/9 휴장, 2/6·2/7 주말 → 2/5(1), 2/4(2)
        assertThat(DeadlineRules.lastBuyDay(LocalDate.of(2027, 2, 10)))
                .isEqualTo(LocalDate.of(2027, 2, 4));
    }

    @Test
    void 평범한_주중_기준일() {
        // Why: 3/31(수) → 3/30(1), 3/29(2)
        assertThat(DeadlineRules.lastBuyDay(LocalDate.of(2027, 3, 31)))
                .isEqualTo(LocalDate.of(2027, 3, 29));
    }

    @Test
    void 연말_2027년도_계산된다() {
        // Why: 12/31(금) 휴장 → 12/30(목) 기준 → 12/29(1), 12/28(2)
        assertThat(DeadlineRules.lastBuyDay(LocalDate.of(2027, 12, 31)))
                .isEqualTo(LocalDate.of(2027, 12, 28));
    }

    @Test
    void 범위_밖이면_계산하지_않는다() {
        // Why: 휴장일을 확인하지 않은 기간이다. 추측하지 않는다
        assertThat(DeadlineRules.lastBuyDay(LocalDate.of(2026, 6, 30))).isNull();
        assertThat(DeadlineRules.lastBuyDay(LocalDate.of(2028, 1, 10))).isNull();
        assertThat(DeadlineRules.lastBuyDay(null)).isNull();
        assertThatThrownBy(() -> MarketCalendar.isTradingDay(LocalDate.of(2028, 1, 3)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 매수청구_증권사_마감() {
        // Why: 종료일 2027-03-22(월) → 3/19(금)(1), 3/18(목)(2)
        assertThat(DeadlineRules.brokerAppraisalDeadline(LocalDate.of(2027, 3, 22)))
                .isEqualTo(LocalDate.of(2027, 3, 18));
    }

    @Test
    void 거래일_판정() {
        assertThat(MarketCalendar.isTradingDay(LocalDate.of(2027, 1, 1))).isFalse();   // 신정
        assertThat(MarketCalendar.isTradingDay(LocalDate.of(2027, 1, 2))).isFalse();   // 토요일
        assertThat(MarketCalendar.isTradingDay(LocalDate.of(2027, 1, 4))).isTrue();    // 첫 거래일
        assertThat(MarketCalendar.onOrBefore(LocalDate.of(2026, 12, 31))).isEqualTo(LocalDate.of(2026, 12, 30));
    }
}
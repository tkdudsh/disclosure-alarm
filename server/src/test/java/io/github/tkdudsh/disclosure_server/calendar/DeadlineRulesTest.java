package io.github.tkdudsh.disclosure_server.calendar;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DeadlineRulesTest {

    private static final MarketCalendar CALENDAR = MarketCalendar.fixed(TestCalendars.KRX_2026_2027);
    private static final DeadlineRules RULES = new DeadlineRules(CALENDAR);

    @Test
    void 연말_배당_매수마감은_12월_28일() {
        // Why: 실제 2026년 결산배당. 12/31 휴장 → 12/30 기준, 12/25 성탄절을 건너뛴다
        assertThat(RULES.lastBuyDay(LocalDate.of(2026, 12, 31))).isEqualTo(LocalDate.of(2026, 12, 28));
    }

    @Test
    void 설_연휴를_건너뛴다() {
        // Why: 2/10(수) 기준일. 2/8·2/9 휴장, 2/6·2/7 주말 → 2/5(1), 2/4(2)
        assertThat(RULES.lastBuyDay(LocalDate.of(2027, 2, 10))).isEqualTo(LocalDate.of(2027, 2, 4));
    }

    @Test
    void 평범한_주중_기준일() {
        assertThat(RULES.lastBuyDay(LocalDate.of(2027, 3, 31))).isEqualTo(LocalDate.of(2027, 3, 29));
    }

    @Test
    void 연말_2027년도_계산된다() {
        assertThat(RULES.lastBuyDay(LocalDate.of(2027, 12, 31))).isEqualTo(LocalDate.of(2027, 12, 28));
    }

    @Test
    void 범위_밖이면_계산하지_않는다() {
        assertThat(RULES.lastBuyDay(LocalDate.of(2026, 6, 30))).isNull();
        assertThat(RULES.lastBuyDay(LocalDate.of(2028, 1, 10))).isNull();   // Why: 표에 2028년이 없다
        assertThat(RULES.lastBuyDay(null)).isNull();
        assertThatThrownBy(() -> CALENDAR.isTradingDay(LocalDate.of(2028, 1, 3)))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 매수청구_증권사_마감() {
        assertThat(RULES.brokerAppraisalDeadline(LocalDate.of(2027, 3, 22))).isEqualTo(LocalDate.of(2027, 3, 18));
    }

    @Test
    void 거래일_판정() {
        assertThat(CALENDAR.isTradingDay(LocalDate.of(2027, 1, 1))).isFalse();
        assertThat(CALENDAR.isTradingDay(LocalDate.of(2027, 1, 2))).isFalse();
        assertThat(CALENDAR.isTradingDay(LocalDate.of(2027, 1, 4))).isTrue();
        assertThat(CALENDAR.onOrBefore(LocalDate.of(2026, 12, 31))).isEqualTo(LocalDate.of(2026, 12, 30));
    }

    // 2-7b: 임시공휴일을 표에 넣으면 마감일이 바뀐다
    @Test
    void 임시공휴일을_넣으면_반영된다() {
        List<LocalDate> withExtra = new ArrayList<>(TestCalendars.KRX_2026_2027);
        withExtra.add(LocalDate.of(2026, 12, 28));   // Why: 12/28(월)이 임시공휴일이 됐다고 가정
        DeadlineRules rules = new DeadlineRules(MarketCalendar.fixed(withExtra));

        // Why: 12/30 기준 → 12/29(1), 12/28 휴장, 12/25 휴장 → 12/24(2)
        assertThat(rules.lastBuyDay(LocalDate.of(2026, 12, 31))).isEqualTo(LocalDate.of(2026, 12, 24));
    }

    // 2-7b: 표가 비어 있으면 아무것도 계산하지 않는다
    @Test
    void 표가_비면_계산하지_않는다() {
        DeadlineRules rules = new DeadlineRules(MarketCalendar.fixed(List.of()));
        assertThat(rules.lastBuyDay(LocalDate.of(2026, 12, 31))).isNull();
    }
}
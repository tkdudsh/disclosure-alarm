package io.github.tkdudsh.disclosure_server.calendar;

import java.time.LocalDate;
import java.util.List;

// 2-7b: 테스트는 DB 없이 돈다. DB market_holiday 표와 같은 18일
public final class TestCalendars {

    public static final List<LocalDate> KRX_2026_2027 = List.of(
            LocalDate.of(2026, 12, 25), LocalDate.of(2026, 12, 31),
            LocalDate.of(2027, 1, 1), LocalDate.of(2027, 2, 8), LocalDate.of(2027, 2, 9),
            LocalDate.of(2027, 3, 1), LocalDate.of(2027, 5, 3), LocalDate.of(2027, 5, 5),
            LocalDate.of(2027, 5, 13), LocalDate.of(2027, 7, 19), LocalDate.of(2027, 8, 16),
            LocalDate.of(2027, 9, 14), LocalDate.of(2027, 9, 15), LocalDate.of(2027, 9, 16),
            LocalDate.of(2027, 10, 4), LocalDate.of(2027, 10, 11), LocalDate.of(2027, 12, 27),
            LocalDate.of(2027, 12, 31));

    private TestCalendars() {
    }

    public static DeadlineRules deadlines() {
        return new DeadlineRules(MarketCalendar.fixed(KRX_2026_2027));
    }
}
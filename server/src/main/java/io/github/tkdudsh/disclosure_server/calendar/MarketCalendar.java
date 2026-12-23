package io.github.tkdudsh.disclosure_server.calendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;

// 2-7: 한국거래소 거래일 달력. 주말과 휴장일을 뺀다
// Why: 저장하는 값이 없고 규칙만 있어서 static 도구 클래스로 둔다 (DartValueParser와 같은 방식)
public final class MarketCalendar {

    // Why: 확인한 범위만 쓴다. 범위 밖은 모르는 휴장일이 있을 수 있다
    static final LocalDate COVERED_FROM = LocalDate.of(2026, 11, 1);
    static final LocalDate COVERED_TO = LocalDate.of(2027, 12, 31);

    // 출처: 한국거래소 연말 휴장 발표(2026-12-17), 우주항공청 2027년 월력요항
    // Why: 임시공휴일이 지정되면 여기에 추가한다. 빠지면 마감일이 하루 늦게 계산된다
    private static final Set<LocalDate> HOLIDAYS = Set.of(
            // 2026년 11~12월
            LocalDate.of(2026, 12, 25),   // 성탄절
            LocalDate.of(2026, 12, 31),   // 연말 휴장
            // 2027년 (평일 16일)
            LocalDate.of(2027, 1, 1),     // 신정
            LocalDate.of(2027, 2, 8),     // 설날
            LocalDate.of(2027, 2, 9),     // 설날 대체
            LocalDate.of(2027, 3, 1),     // 삼일절
            LocalDate.of(2027, 5, 3),     // 노동절 대체 (5/1 토)
            LocalDate.of(2027, 5, 5),     // 어린이날
            LocalDate.of(2027, 5, 13),    // 부처님오신날
            LocalDate.of(2027, 7, 19),    // 제헌절 대체 (7/17 토)
            LocalDate.of(2027, 8, 16),    // 광복절 대체 (8/15 일)
            LocalDate.of(2027, 9, 14),    // 추석
            LocalDate.of(2027, 9, 15),    // 추석
            LocalDate.of(2027, 9, 16),    // 추석
            LocalDate.of(2027, 10, 4),    // 개천절 대체 (10/3 일)
            LocalDate.of(2027, 10, 11),   // 한글날 대체 (10/9 토)
            LocalDate.of(2027, 12, 27),   // 성탄절 대체 (12/25 토)
            LocalDate.of(2027, 12, 31)    // 연말 휴장
    );

    private MarketCalendar() {
    }

    /** 이 날짜를 계산할 수 있는지 (확인한 범위 안인지) */
    public static boolean covers(LocalDate date) {
        return !date.isBefore(COVERED_FROM) && !date.isAfter(COVERED_TO);
    }

    public static boolean isTradingDay(LocalDate date) {
        // Why: 범위 밖을 "거래일"이라고 답하면 추측이 된다. 바로 멈춘다
        if (!covers(date)) {
            throw new IllegalStateException("휴장일 목록 밖 날짜: " + date);
        }
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !HOLIDAYS.contains(date);
    }

    /** 이날이거나, 이날 전의 가장 가까운 거래일 (12/31 휴장 → 12/30) */
    public static LocalDate onOrBefore(LocalDate date) {
        LocalDate d = date;
        while (!isTradingDay(d)) {
            d = d.minusDays(1);
        }
        return d;
    }

    /** n거래일 전 */
    public static LocalDate minusTradingDays(LocalDate date, int n) {
        LocalDate d = date;
        int count = 0;
        while (count < n) {
            d = d.minusDays(1);
            if (isTradingDay(d)) {
                count++;
            }
        }
        return d;
    }
}
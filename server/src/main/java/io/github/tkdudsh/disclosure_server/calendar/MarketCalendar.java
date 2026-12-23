package io.github.tkdudsh.disclosure_server.calendar;

import io.github.tkdudsh.disclosure_server.entity.MarketHoliday;
import io.github.tkdudsh.disclosure_server.repository.MarketHolidayRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

// 2-7: 한국거래소 거래일 달력. 주말과 휴장일을 뺀다
// 2-7b: 휴장일을 DB 표(market_holiday)에서 읽는다. 표를 고치면 배포 없이 반영된다
@Component
public class MarketCalendar {

    // Why: 이전 날짜는 휴장일을 확인하지 않았다. 지난 마감일은 알림에 필요 없다
    static final LocalDate COVERED_FROM = LocalDate.of(2026, 11, 1);
    // Why: 계산할 때마다 DB를 부르지 않는다. 표를 고치면 이 시간 안에 반영된다
    private static final Duration RELOAD_AFTER = Duration.ofMinutes(10);

    // Why: 읽어 온 휴장일과 확인한 범위를 한 묶음으로 바꿔 끼운다. 읽는 도중 반만 바뀐 상태가 없다
    private record Snapshot(Set<LocalDate> holidays, LocalDate coveredTo, Instant loadedAt) {
    }

    private final Supplier<List<LocalDate>> source;
    private final Clock clock;
    private volatile Snapshot snapshot;   // Why: 여러 요청이 동시에 읽어도 최신 묶음을 본다

    // Why: 서버에서는 DB 표를 읽는다
    @Autowired
    public MarketCalendar(MarketHolidayRepository repository) {
        this(() -> repository.findAll().stream().map(MarketHoliday::getHolidayDate).toList(), Clock.systemUTC());
    }

    MarketCalendar(Supplier<List<LocalDate>> source, Clock clock) {
        this.source = source;
        this.clock = clock;
    }

    /** 테스트용: 정해진 휴장일로 만든다 (DB 없음) */
    public static MarketCalendar fixed(Collection<LocalDate> holidays) {
        List<LocalDate> copy = List.copyOf(holidays);
        return new MarketCalendar(() -> copy, Clock.systemUTC());
    }

    private Snapshot current() {
        Snapshot s = snapshot;
        Instant now = clock.instant();
        if (s == null || s.loadedAt().plus(RELOAD_AFTER).isBefore(now)) {
            List<LocalDate> dates = source.get();
            // Why: 표에 있는 가장 늦은 해의 연말까지를 확인한 범위로 본다. 표가 비면 아무것도 계산하지 않는다
            LocalDate coveredTo = dates.stream()
                    .max(Comparator.naturalOrder())
                    .map(d -> LocalDate.of(d.getYear(), 12, 31))
                    .orElse(COVERED_FROM.minusDays(1));
            s = new Snapshot(Set.copyOf(dates), coveredTo, now);
            snapshot = s;
        }
        return s;
    }

    /** 이 날짜를 계산할 수 있는지 (확인한 범위 안인지) */
    public boolean covers(LocalDate date) {
        Snapshot s = current();
        return !date.isBefore(COVERED_FROM) && !date.isAfter(s.coveredTo());
    }

    public boolean isTradingDay(LocalDate date) {
        // Why: 범위 밖을 "거래일"이라고 답하면 추측이 된다. 바로 멈춘다
        if (!covers(date)) {
            throw new IllegalStateException("휴장일 목록 밖 날짜: " + date);
        }
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !current().holidays().contains(date);
    }

    /** 이날이거나, 이날 전의 가장 가까운 거래일 (12/31 휴장 → 12/30) */
    public LocalDate onOrBefore(LocalDate date) {
        LocalDate d = date;
        while (!isTradingDay(d)) {
            d = d.minusDays(1);
        }
        return d;
    }

    /** n거래일 전 */
    public LocalDate minusTradingDays(LocalDate date, int n) {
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
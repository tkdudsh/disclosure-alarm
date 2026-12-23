package io.github.tkdudsh.disclosure_server.explain;

import io.github.tkdudsh.disclosure_server.calendar.TestCalendars;   // 2-7b
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class EventExplainerTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    // Why: 오늘 날짜를 고정해야 "지났어요" 같은 문장을 확인할 수 있다
    // 2-7b: 휴장일은 DB 대신 테스트용 고정 달력(표와 같은 18일)을 쓴다
    private static EventExplainer on(LocalDate today) {
        return new EventExplainer(TestCalendars.deadlines(),
                Clock.fixed(today.atStartOfDay(SEOUL).toInstant(), SEOUL));
    }

    private static final EventExplainer TODAY = on(LocalDate.of(2026, 12, 23));

    private static CorporateEvent event(EventType type, Grade grade, Long price, String ratio) {
        return CorporateEvent.builder().type(type).grade(grade).status(EventStatus.PLANNED).groupKey("TEST")
                .unitPrice(price).ratio(ratio == null ? null : new BigDecimal(ratio)).build();
    }

    private static EventSchedule schedule(ScheduleKind kind, LocalDate start, LocalDate end, boolean computed) {
        return EventSchedule.builder().kind(kind).startDate(start).endDate(end)
                .actionRequired(true).computed(computed).build();
    }

    private static final EventSchedule RECORD_1231 =
            schedule(ScheduleKind.RECORD_DATE, LocalDate.of(2026, 12, 31), null, false);

    @Test
    void 현금배당_코윈로보틱스() {
        Explanation x = TODAY.explain("코윈로보틱스",
                event(EventType.DIVIDEND, Grade.INFO, 150L, null), List.of(RECORD_1231));

        assertThat(x.title()).isEqualTo("코윈로보틱스 · 현금배당");
        assertThat(x.summary()).isEqualTo("1주당 150원");
        assertThat(x.action()).isEqualTo("12월 28일(월)까지 매수해야 배당을 받을 수 있어요");   // Why: 기준일 12/31이 아니라 매수 마감일
        assertThat(x.deadline()).isEqualTo(LocalDate.of(2026, 12, 28));
        assertThat(x.caution()).isNull();
    }

    @Test
    void 주식배당은_100주_기준으로_보여준다() {
        Explanation x = TODAY.explain("코윈로보틱스",
                event(EventType.DIVIDEND, Grade.INFO, null, "0.0300000"), List.of(RECORD_1231));

        assertThat(x.title()).isEqualTo("코윈로보틱스 · 주식배당");
        assertThat(x.summary()).isEqualTo("1주당 0.03주 (100주 보유 시 3주)");
    }

    @Test
    void 매수마감이_지나면_할일이_없다() {
        Explanation x = on(LocalDate.of(2026, 12, 29)).explain("코윈로보틱스",
                event(EventType.DIVIDEND, Grade.INFO, 150L, null), List.of(RECORD_1231));

        assertThat(x.action()).isEqualTo("매수 마감(12월 28일)이 지났어요. 그 전에 매수한 주식만 받을 수 있어요");
        assertThat(x.deadline()).isNull();
    }

    @Test
    void 공개매수_메타바이오메드() {
        Explanation x = TODAY.explain("메타바이오메드",
                event(EventType.TENDER_OFFER, Grade.DECISION, 5_500L, null),
                List.of(schedule(ScheduleKind.TENDER_PERIOD, LocalDate.of(2026, 12, 22), LocalDate.of(2027, 1, 11), false)));

        assertThat(x.title()).isEqualTo("메타바이오메드 · 공개매수");
        assertThat(x.summary()).isEqualTo("1주당 5,500원에 공개매수");
        assertThat(x.action()).isEqualTo("팔려면 1월 11일(월)까지 증권사에서 응모하세요");
        assertThat(x.deadline()).isEqualTo(LocalDate.of(2027, 1, 11));
        assertThat(x.caution()).isEqualTo("증권사마다 마감 시각이 달라요");
    }

    @Test
    void 영업양도_매수청구는_예상_날짜로_알린다() {
        Explanation x = TODAY.explain("아티스트컴퍼니",
                event(EventType.BUSINESS_TRANSFER, Grade.DECISION, 2_634L, null),
                List.of(schedule(ScheduleKind.MEETING, LocalDate.of(2027, 3, 2), null, false),
                        schedule(ScheduleKind.APPRAISAL_RIGHT, LocalDate.of(2027, 3, 2), LocalDate.of(2027, 3, 22), true)));

        assertThat(x.summary()).isEqualTo("반대 주주는 1주당 2,634원에 매수청구 가능");
        // Why: 종료일 3/22(월) → 증권사 마감 2영업일 전 3/18(목)
        assertThat(x.action()).isEqualTo("주총 전 반대 의사를 알리고, 3월 18일(목)까지 증권사에서 매수청구하세요");
        assertThat(x.caution()).contains("예상");
    }

    @Test
    void 위험한_전환사채() {
        Explanation x = TODAY.explain("테스트회사",
                event(EventType.CONVERTIBLE_BOND, Grade.RISK, null, "38.8738600"), List.of());

        assertThat(x.summary()).isEqualTo("전환사채 발행. 모두 전환되면 주식 수 38.9% 증가");
        assertThat(x.action()).isEqualTo("할 일 없음");
        assertThat(x.caution()).isNotNull();
    }

    @Test
    void 상세_처리가_실패하면_제목으로_알린다() {
        Explanation x = TODAY.fallback("메타바이오메드", "공개매수신고서");

        assertThat(x.title()).isEqualTo("메타바이오메드 · 공시");
        assertThat(x.summary()).isEqualTo("'공개매수신고서' 공시");
        assertThat(x.action()).isEqualTo("자세한 내용은 원문에서 확인하세요");
    }
}
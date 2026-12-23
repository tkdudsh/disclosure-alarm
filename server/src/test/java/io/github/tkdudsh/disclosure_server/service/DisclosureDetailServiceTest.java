package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureDetailResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.ScheduleResponse;
import io.github.tkdudsh.disclosure_server.entity.Company;
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import io.github.tkdudsh.disclosure_server.explain.EventExplainer;
import io.github.tkdudsh.disclosure_server.explain.Explanation;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import io.github.tkdudsh.disclosure_server.repository.EventScheduleRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Why: DB 없이 "이벤트가 있을 때·없을 때·설명이 실패할 때" 응답이 어떻게 달라지는지 확인한다
class DisclosureDetailServiceTest {

    private static final String RCEPT_NO = "20261222000001";

    private final DisclosureRepository disclosureRepository = mock(DisclosureRepository.class);
    private final EventScheduleRepository scheduleRepository = mock(EventScheduleRepository.class);
    private final EventExplainer explainer = mock(EventExplainer.class);
    private final AppQueryService service = new AppQueryService(mock(CompanyRepository.class),
            disclosureRepository, scheduleRepository, explainer);

    private final Company company = new Company("00126380", "005930", "삼성전자", "Y");
    private final CorporateEvent event = CorporateEvent.builder()
            .company(company).type(EventType.DIVIDEND).grade(Grade.INFO).status(EventStatus.CONFIRMED)
            .groupKey("DIVIDEND:test")
            .build();

    private Disclosure disclosure() {
        Disclosure d = Disclosure.builder()
                .rceptNo(RCEPT_NO).company(company)
                .reportName("현금ㆍ현물배당결정").reportNameRaw("[기재정정]현금ㆍ현물배당결정")
                .rceptDate(LocalDate.of(2026, 12, 22)).grade(Grade.INFO)
                .build();
        when(disclosureRepository.findById(RCEPT_NO)).thenReturn(Optional.of(d));
        return d;
    }

    private EventSchedule schedule(ScheduleKind kind, LocalDate start) {
        return EventSchedule.builder().event(event).kind(kind).startDate(start)
                .actionRequired(true).computed(false)
                .build();
    }

    @Test
    void 이벤트가_있으면_설명과_날짜순_일정을_준다() {
        disclosure().finishDetail(Grade.INFO, event);
        List<EventSchedule> schedules = List.of(
                schedule(ScheduleKind.PAYMENT, LocalDate.of(2027, 1, 20)),
                schedule(ScheduleKind.RECORD_DATE, LocalDate.of(2026, 12, 31)));
        when(scheduleRepository.findByEventIn(List.of(event))).thenReturn(schedules);
        when(explainer.explain("삼성전자", event, schedules)).thenReturn(new Explanation(
                "삼성전자 · 현금배당", "1주당 361원", "12월 28일(월)까지 매수해야 배당을 받을 수 있어요",
                null, LocalDate.of(2026, 12, 28)));

        DisclosureDetailResponse r = service.disclosureDetail(RCEPT_NO).orElseThrow();

        assertThat(r.title()).isEqualTo("삼성전자 · 현금배당");
        assertThat(r.summary()).isEqualTo("1주당 361원");
        assertThat(r.action()).startsWith("12월 28일(월)");
        assertThat(r.deadline()).isEqualTo(LocalDate.of(2026, 12, 28));
        assertThat(r.reportName()).isEqualTo("[기재정정]현금ㆍ현물배당결정");
        assertThat(r.detailed()).isTrue();
        assertThat(r.dartUrl()).isEqualTo("https://dart.fss.or.kr/dsaf001/main.do?rcpNo=20261222000001");
        assertThat(r.schedules()).extracting(ScheduleResponse::kind)
                .containsExactly(ScheduleKind.RECORD_DATE, ScheduleKind.PAYMENT);
    }

    @Test
    void 이벤트가_없으면_fallback_설명과_빈_일정() {
        disclosure();
        when(explainer.fallback("삼성전자", "현금ㆍ현물배당결정")).thenReturn(new Explanation(
                "삼성전자 · 공시", "'현금ㆍ현물배당결정' 공시", "자세한 내용은 원문에서 확인하세요", null, null));

        DisclosureDetailResponse r = service.disclosureDetail(RCEPT_NO).orElseThrow();

        assertThat(r.title()).isEqualTo("삼성전자 · 공시");
        assertThat(r.detailed()).isFalse();
        assertThat(r.schedules()).isEmpty();
    }

    @Test
    void 설명_만들기가_실패해도_fallback과_일정은_준다() {
        disclosure().finishDetail(Grade.INFO, event);
        List<EventSchedule> schedules = List.of(schedule(ScheduleKind.RECORD_DATE, LocalDate.of(2026, 12, 31)));
        when(scheduleRepository.findByEventIn(List.of(event))).thenReturn(schedules);
        when(explainer.explain("삼성전자", event, schedules)).thenThrow(new IllegalStateException("실패"));
        when(explainer.fallback("삼성전자", "현금ㆍ현물배당결정")).thenReturn(new Explanation(
                "삼성전자 · 공시", "요약", "원문 확인", null, null));

        DisclosureDetailResponse r = service.disclosureDetail(RCEPT_NO).orElseThrow();

        assertThat(r.title()).isEqualTo("삼성전자 · 공시");
        assertThat(r.detailed()).isFalse();
        assertThat(r.schedules()).hasSize(1);
    }

    @Test
    void 없는_접수번호는_빈_값() {
        when(disclosureRepository.findById("00000000000000")).thenReturn(Optional.empty());

        assertThat(service.disclosureDetail("00000000000000")).isEmpty();
    }
}

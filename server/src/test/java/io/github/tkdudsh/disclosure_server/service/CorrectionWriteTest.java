package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.detail.DetailResult;
import io.github.tkdudsh.disclosure_server.entity.*;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.CorporateEventRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import io.github.tkdudsh.disclosure_server.repository.EventScheduleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional   // Why: 테스트가 끝나면 DB 변경을 모두 되돌린다. 실제 데이터를 어지럽히지 않는다
class CorrectionWriteTest {

    @Autowired DetailWriter detailWriter;
    @Autowired CompanyRepository companyRepository;
    @Autowired CorporateEventRepository eventRepository;
    @Autowired EventScheduleRepository scheduleRepository;
    @Autowired DisclosureRepository disclosureRepository;

    // Why: 실제 접수번호와 겹치지 않게 T로 시작하는 14자리 가짜 번호를 쓴다
    private Disclosure disclosure(Company company, String rceptNo, boolean correction) {
        return Disclosure.builder()
                .rceptNo(rceptNo).company(company)
                .reportName("주요사항보고서(무상증자결정)").reportNameRaw("테스트")
                .rceptDate(LocalDate.of(2026, 12, 3)).detectedAt(LocalDateTime.now())
                .grade(Grade.INFO).isCorrection(correction).detailStatus(DetailStatus.PENDING)
                .build();
    }

    // Why: 무상증자 처리기가 돌려주는 것과 같은 모양의 결과
    private DetailResult bonus(Company company, String rceptNo, long newShares, LocalDate listing) {
        CorporateEvent event = CorporateEvent.builder()
                .company(company).type(EventType.BONUS_ISSUE).grade(Grade.INFO).status(EventStatus.CONFIRMED)
                .groupKey("BONUS_ISSUE:" + rceptNo).newShares(newShares).rawJson("{}")
                .build();
        EventSchedule listingDay = EventSchedule.builder()
                .event(event).kind(ScheduleKind.LISTING).startDate(listing)
                .actionRequired(false).computed(false)
                .build();
        return new DetailResult(Grade.INFO, event, List.of(listingDay));
    }

    private List<CorporateEvent> bonusEvents() {
        return eventRepository.findOpenEvents(
                "00155586", EventType.BONUS_ISSUE, EventStatus.CANCELLED, LocalDateTime.now().minusDays(1));
    }

    @Test
    void 정정이면_원래_사건을_고친다() {
        Company hlb = companyRepository.findById("00155586").orElseThrow();   // HLB이노베이션

        detailWriter.write(disclosure(hlb, "T0000000000001", false),
                bonus(hlb, "T0000000000001", 1_731_906L, LocalDate.of(2027, 1, 7)));
        detailWriter.write(disclosure(hlb, "T0000000000002", true),
                bonus(hlb, "T0000000000002", 1_732_760L, LocalDate.of(2027, 1, 8)));

        List<CorporateEvent> events = bonusEvents();
        assertThat(events).hasSize(1);                                  // Why: 사건이 두 개가 아니라 하나다
        CorporateEvent event = events.get(0);
        assertThat(event.getNewShares()).isEqualTo(1_732_760L);          // Why: 정정된 값으로 바뀌었다
        assertThat(scheduleRepository.findByEventAndKind(event, ScheduleKind.LISTING).orElseThrow()
                .getStartDate()).isEqualTo(LocalDate.of(2027, 1, 8));    // Why: 일정도 고쳐졌다 (두 개가 아님)
        // Why: 정정본 번호로도 같은 사건을 찾는다 (증권신고서가 쓰는 길)
        assertThat(disclosureRepository.findEventByRceptNo("T0000000000002")).contains(event);
    }

    @Test
    void 원본이_없으면_정정본으로_새_사건() {
        Company hlb = companyRepository.findById("00155586").orElseThrow();

        detailWriter.write(disclosure(hlb, "T0000000000003", true),
                bonus(hlb, "T0000000000003", 100L, LocalDate.of(2027, 1, 8)));

        assertThat(bonusEvents()).hasSize(1);
    }

    @Test
    void 후보가_둘이면_추측하지_않는다() {
        Company hlb = companyRepository.findById("00155586").orElseThrow();
        detailWriter.write(disclosure(hlb, "T0000000000004", false), bonus(hlb, "T0000000000004", 1L, LocalDate.of(2027, 1, 8)));
        detailWriter.write(disclosure(hlb, "T0000000000005", false), bonus(hlb, "T0000000000005", 2L, LocalDate.of(2027, 2, 8)));

        assertThatThrownBy(() -> detailWriter.write(disclosure(hlb, "T0000000000006", true),
                bonus(hlb, "T0000000000006", 3L, LocalDate.of(2027, 3, 8))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("후보가 2개");
    }
}
package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.detail.DetailResult;
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.DetailStatus;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.repository.CorporateEventRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import io.github.tkdudsh.disclosure_server.repository.EventScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

// Why: DB 저장만 따로 뺀 클래스. @Transactional은 다른 클래스에서 부를 때만 작동해서 서비스와 나눴다
@Component
@RequiredArgsConstructor
public class DetailWriter {

    private static final int LOOKBACK_MONTHS = 6;   // Why: 원래 사건 후보는 최근 6개월 안에 만든 것만 본다

    private final CorporateEventRepository eventRepository;
    private final EventScheduleRepository scheduleRepository;
    private final DisclosureRepository disclosureRepository;

    // Why: 사건·일정·공시 상태를 한 번에 저장한다. 하나라도 실패하면 전부 취소된다
    @Transactional
    public void write(Disclosure disclosure, DetailResult result) {
        CorporateEvent event = result.event();

        if (event != null) {
            // 2-6e: 정정 공시가 새 사건을 만들려 하면, 먼저 원래 사건을 찾아 그쪽을 고친다
            if (event.getId() == null && disclosure.isCorrection()) {
                event = mergeIntoOriginal(disclosure, event);
            }

            if (event.getId() == null) {
                // Why: 처음 보는 사건. 사건을 먼저 저장해야 id가 생기고 일정이 그 id를 가리킨다
                eventRepository.save(event);
                scheduleRepository.saveAll(result.schedules());
            } else {
                // Why: 이미 있는 사건(정정, 증권신고서). 같은 종류 일정은 날짜만 고치고 없는 종류만 추가한다
                event = eventRepository.save(event);
                upsertSchedules(event, result.schedules());
            }
        }

        disclosure.finishDetail(result.grade(), event);
        disclosureRepository.save(disclosure);
    }

    @Transactional
    public void mark(Disclosure disclosure, DetailStatus status) {
        disclosure.markDetail(status);
        disclosureRepository.save(disclosure);
    }

    // Why: 정정본에는 원본 접수번호가 없다. 같은 회사·같은 종류의 진행 중인 사건을 찾는다
    private CorporateEvent mergeIntoOriginal(Disclosure disclosure, CorporateEvent corrected) {
        List<CorporateEvent> candidates = eventRepository.findOpenEvents(
                disclosure.getCompany().getCorpCode(), corrected.getType(),
                EventStatus.CANCELLED, LocalDateTime.now().minusMonths(LOOKBACK_MONTHS));

        if (candidates.isEmpty()) {
            return corrected;    // Why: 원본을 못 봤다. 정정본으로 새 사건을 만든다
        }
        if (candidates.size() > 1) {
            // Why: 어느 사건의 정정인지 규칙으로 알 수 없다. 추측하지 않고 FAILED로 둔다
            throw new IllegalStateException("원래 사건 후보가 " + candidates.size() + "개: " + corrected.getType());
        }
        CorporateEvent original = candidates.get(0);
        original.applyCorrection(corrected);
        return original;
    }

    // Why: 정정으로 같은 일정이 두 개 생기지 않게, 종류별로 하나만 둔다
    private void upsertSchedules(CorporateEvent event, List<EventSchedule> schedules) {
        for (EventSchedule s : schedules) {
            scheduleRepository.findByEventAndKind(event, s.getKind())
                    .ifPresentOrElse(
                            existing -> existing.updateDates(s.getStartDate(), s.getEndDate(), s.isActionRequired()),
                            () -> scheduleRepository.save(EventSchedule.builder()
                                    .event(event)
                                    .kind(s.getKind())
                                    .startDate(s.getStartDate())
                                    .endDate(s.getEndDate())
                                    .actionRequired(s.isActionRequired())
                                    .computed(s.isComputed())
                                    .build()));
        }
    }
}
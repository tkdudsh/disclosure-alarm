package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.detail.DetailResult;
import io.github.tkdudsh.disclosure_server.entity.DetailStatus;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.repository.CorporateEventRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import io.github.tkdudsh.disclosure_server.repository.EventScheduleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Why: DB 저장만 따로 뺀 클래스. @Transactional은 다른 클래스에서 부를 때만 작동해서 서비스와 나눴다
@Component
@RequiredArgsConstructor
public class DetailWriter {

    private final CorporateEventRepository eventRepository;
    private final EventScheduleRepository scheduleRepository;
    private final DisclosureRepository disclosureRepository;

    // Why: 사건·일정·공시 상태를 한 번에 저장한다. 하나라도 실패하면 전부 취소되어 "사건만 있고 공시는 대기" 같은 어긋남이 없다
    @Transactional
    public void write(Disclosure disclosure, DetailResult result) {
        if (result.event() != null) {
            eventRepository.save(result.event());          // Why: 사건을 먼저 저장해야 id가 생기고, 일정이 그 id를 가리킨다
            scheduleRepository.saveAll(result.schedules());
        }
        disclosure.finishDetail(result.grade(), result.event());
        disclosureRepository.save(disclosure);
    }

    @Transactional
    public void mark(Disclosure disclosure, DetailStatus status) {
        disclosure.markDetail(status);
        disclosureRepository.save(disclosure);
    }
}
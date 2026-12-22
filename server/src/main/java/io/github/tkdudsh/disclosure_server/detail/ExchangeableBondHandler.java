package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// 2-6d: 교환사채권발행결정. 회사가 가진 주식(대개 다른 회사 주식)으로 바꿔 주는 사채
@Component
public class ExchangeableBondHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(교환사채권발행결정)", "교환사채권발행결정");
    }

    @Override
    public String apiName() {
        return "exbdIsDecsn";
    }

    // Why: 새 주식을 발행하지 않아 내 지분이 줄지 않는다. 청약할 수 있을 때만 결정
    static Grade gradeOf(String method) {
        if (method == null) {
            throw new IllegalStateException("사채 발행방법이 비어 있음");
        }
        if (method.contains("사모")) {
            return Grade.INFO;
        }
        if (method.contains("공모") || method.contains("주주배정") || method.contains("주주우선")) {
            return Grade.DECISION;
        }
        throw new IllegalStateException("처음 보는 사채 발행방법: " + method);
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        Grade grade = gradeOf(item.text("bdis_mthn"));

        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.EXCHANGEABLE_BOND)
                .grade(grade)
                .status(EventStatus.PLANNED)
                .groupKey("EXCHANGEABLE_BOND:" + disclosure.getRceptNo())
                .unitPrice(item.number("ex_prc"))   // Why: 교환가액
                .rawJson(item.rawJson())             // Why: 교환대상 회사(extg)는 문장이라 원문에만 둔다
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        if (grade == Grade.DECISION) {
            addSchedule(schedules, event, ScheduleKind.SUBSCRIPTION, item.date("sbd"), null, true);
        }
        return new DetailResult(grade, event, schedules);
    }
}
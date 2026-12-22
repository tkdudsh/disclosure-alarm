package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

// 2-6f: 주식배당결정. 돈 대신 주식을 나눠 준다
@Component
public class StockDividendHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주식배당결정");
    }

    @Override
    public String apiName() {
        return "document";
    }

    @Override
    public List<Map<String, String>> fetchFor(DartClient dartClient, Disclosure disclosure,
                                              LocalDate from, LocalDate to) {
        return DocumentTable.fetchRows(dartClient, disclosure.getRceptNo());
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        // Why: 칸 이름은 원문 그대로다. "(주)" 앞에 띄어쓰기가 있는 칸과 없는 칸이 섞여 있다
        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.DIVIDEND)
                .grade(Grade.INFO)
                .status(EventStatus.PLANNED)   // Why: 주식배당은 주총 안건이다
                .groupKey("DIVIDEND:" + disclosure.getRceptNo())
                .ratio(item.decimal("1주당 배당주식수 (주)|보통주식"))   // Why: 1주당 받는 주식 수 (예: 0.03)
                .newShares(item.number("배당주식총수 (주)|보통주식"))
                .prevShares(item.number("발행주식총수(주)|보통주식"))
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, item.date("배당기준일"), null, true);
        return new DetailResult(Grade.INFO, event, schedules);
    }
}
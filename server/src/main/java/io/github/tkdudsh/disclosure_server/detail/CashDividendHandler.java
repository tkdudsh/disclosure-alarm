package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.client.DartValueParser;          // 2-6g
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.springframework.stereotype.Component;

import java.time.DateTimeException;                                         // 2-6g
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

// 2-6f: 현금〆현물배당결정. 상세 API가 없어 원문 표를 읽는다
// 2-6g: 필수 = 1주당 배당금, 배당기준일. 나머지는 있으면 넣고 없으면 뺀다
@Component
public class CashDividendHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("현금현물배당결정");
    }

    @Override
    public String apiName() {
        return "document";   // Why: 상세 API 대신 원문을 쓴다는 표시
    }

    @Override
    public List<Map<String, String>> fetchFor(DartClient dartClient, Disclosure disclosure,
                                              LocalDate from, LocalDate to) {
        return DocumentTable.fetchRows(dartClient, disclosure.getRceptNo());
    }

    // Why: 주총 승인이 남아 있으면 아직 바뀔 수 있다. 이사회가 승인하면 확정이다
    static EventStatus statusOf(String approver) {
        return approver != null && approver.contains("이사회") ? EventStatus.CONFIRMED : EventStatus.PLANNED;
    }

    // 2-6g: 선택 칸 날짜. 모양이 달라 못 읽으면 그 일정만 빼고 넘어간다
    // Why: 지급일을 못 읽었다고 기준일 알림까지 막으면 안 된다
    static LocalDate optionalDate(String value) {
        try {
            return DartValueParser.parseDate(value);
        } catch (IllegalArgumentException | DateTimeException e) {
            return null;
        }
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        Map<String, String> f = item.fields();                                 // 2-6g
        LocalDate filedOn = disclosure.getRceptDate();                         // 2-6g: 상식 검사 기준

        // 2-6g: 필수 칸. 없거나 이상하면 FAILED
        long amount = SanityCheck.positive(DartValueParser.parseLong(FieldFinder.require(f,
                "1주당 배당금(원)|보통주식", "1주당 배당금(원)|보통주")), "1주당 배당금");
        LocalDate recordDate = SanityCheck.nearFiling(DartValueParser.parseDate(FieldFinder.require(f,
                "배당기준일")), filedOn, "배당기준일");

        // 2-6g: 선택 칸. 없으면 null
        String approver = FieldFinder.find(f, "승인기관");
        LocalDate payDate = optionalDate(FieldFinder.find(f,
                "배당금지급 예정일자", "배당금 지급 예정일자"));

        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.DIVIDEND)
                .grade(Grade.INFO)   // Why: 배당은 내 주식에 좋은 일이다. 기준일만 놓치지 않게 알린다
                .status(statusOf(approver))
                .groupKey("DIVIDEND:" + disclosure.getRceptNo())
                .unitPrice(amount)
                // 2-6g: 배당률은 읽지 않는다. 사용자 행동에 영향이 없다
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        // Why: 이날 주주여야 배당을 받는다. 매수 마감일(2영업일 전)은 2-7에서 계산한다
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, recordDate, null, true);
        // 2-6g: 주총일은 읽지 않는다
        addSchedule(schedules, event, ScheduleKind.PAYMENT, payDate, null, false);
        return new DetailResult(Grade.INFO, event, schedules);
    }
}
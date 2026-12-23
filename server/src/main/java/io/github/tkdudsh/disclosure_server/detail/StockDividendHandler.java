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

import java.math.BigDecimal;                                                 // 2-6g
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

// 2-6f: 주식배당결정. 돈 대신 주식을 나눠 준다
// 2-6g: 필수 = 1주당 배당주식수, 배당기준일. 주식 수 두 칸은 있으면 넣는다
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

    // 2-6g: 선택 칸 숫자. 모양이 달라 못 읽으면 빼고 넘어간다
    static Long optionalLong(String value) {
        try {
            return DartValueParser.parseLong(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        Map<String, String> f = item.fields();                                 // 2-6g
        LocalDate filedOn = disclosure.getRceptDate();

        // 2-6g: 필수 칸. "(주)" 앞 띄어쓰기 차이는 FieldFinder가 무시한다
        BigDecimal perShare = SanityCheck.positive(DartValueParser.parseDecimal(FieldFinder.require(f,
                "1주당 배당주식수(주)|보통주식", "1주당 배당주식수(주)|보통주")), "1주당 배당주식수");
        LocalDate recordDate = SanityCheck.nearFiling(DartValueParser.parseDate(FieldFinder.require(f,
                "배당기준일")), filedOn, "배당기준일");

        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.DIVIDEND)
                .grade(Grade.INFO)
                .status(EventStatus.PLANNED)   // Why: 주식배당은 주총 안건이다
                .groupKey("DIVIDEND:" + disclosure.getRceptNo())
                .ratio(perShare)               // Why: 1주당 받는 주식 수 (예: 0.03)
                // 2-6g: 선택 칸. 없으면 null
                .newShares(optionalLong(FieldFinder.find(f, "배당주식총수(주)|보통주식", "배당주식총수(주)|보통주")))
                .prevShares(optionalLong(FieldFinder.find(f, "발행주식총수(주)|보통주식", "발행주식총수(주)|보통주")))
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, recordDate, null, true);
        return new DetailResult(Grade.INFO, event, schedules);
    }
}
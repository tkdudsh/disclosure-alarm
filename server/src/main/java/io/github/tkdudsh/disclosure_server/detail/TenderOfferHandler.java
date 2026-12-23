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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// 2-6f: 공개매수신고서. 누군가 "이 회사 주식을 이 가격에 사겠다"고 공개로 제안한다
// Why: DART는 이 서류를 대상 회사 밑에 올린다. 사는 회사는 제출인 칸에만 있다
// 2-6g: 필수 = 매수 가격, 공개매수기간. 결제일은 있으면 넣는다
@Component
public class TenderOfferHandler implements DetailHandler {

    // Why: "주당 5,500원"처럼 글자가 붙어 있다. 처음 나오는 숫자(쉼표 포함)만 꺼낸다
    private static final Pattern FIRST_NUMBER = Pattern.compile("\\d[\\d,]*");
    // 2-6f-6: "2026. 12. 03." 모양. 공개매수기간 칸에만 쓰는 날짜 모양이다
    private static final Pattern DOT_DATE = Pattern.compile("(\\d{4})\\.\\s*(\\d{1,2})\\.\\s*(\\d{1,2})\\.");

    @Override
    public Set<String> formKeys() {
        return Set.of("공개매수신고서");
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

    static Long firstNumber(String text) {
        if (text == null) {
            return null;
        }
        Matcher m = FIRST_NUMBER.matcher(text);
        // Why: 숫자가 없으면 추측하지 않는다. FAILED로 두고 원문을 본다
        if (!m.find()) {
            throw new IllegalStateException("숫자가 없음: " + text);
        }
        return Long.parseLong(m.group().replace(",", ""));
    }

    // 2-6f-6: "2026. 12. 03. - 2026. 12. 22.(결제일: 2026. 12. 24.)" → [시작, 종료, 결제일]
    static List<LocalDate> dotDates(String text) {
        if (text == null) {
            throw new IllegalStateException("공개매수기간이 비어 있음");
        }
        List<LocalDate> dates = new ArrayList<>();
        Matcher m = DOT_DATE.matcher(text);
        while (m.find()) {
            // Why: 13월 같은 잘못된 날짜면 LocalDate.of가 예외를 던져 FAILED가 된다
            dates.add(LocalDate.of(Integer.parseInt(m.group(1)),
                    Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))));
        }
        // Why: 시작·종료 둘 다 없거나 순서가 뒤집혔으면 모양이 다른 것이다. 추측하지 않는다
        if (dates.size() < 2 || dates.get(1).isBefore(dates.get(0))) {
            throw new IllegalStateException("공개매수기간 모양이 다름: " + text);
        }
        return dates;
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        Map<String, String> f = item.fields();                                 // 2-6g
        LocalDate filedOn = disclosure.getRceptDate();                         // 2-6g: 상식 검사 기준

        // 2-6g: 필수 칸 두 개. 띄어쓰기 차이는 FieldFinder가 무시한다
        long price = SanityCheck.positive(firstNumber(FieldFinder.require(f,
                "공개매수대상 주식등|매수 가격", "공개매수대상 주식등|매수가격")), "매수 가격");
        List<LocalDate> dates = dotDates(FieldFinder.require(f, "공개매수기간"));
        // 2-6g: 응모 마감일이 핵심 날짜다. 공시일 앞뒤 1년 안이어야 한다
        SanityCheck.nearFiling(dates.get(1), filedOn, "응모 마감일");

        // Why: 팔지 말지 내가 정해야 한다. 보통 시세보다 비싸게 사 주는 기회다
        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.TENDER_OFFER)
                .grade(Grade.DECISION)
                .status(EventStatus.PLANNED)
                .groupKey("TENDER_OFFER:" + disclosure.getRceptNo())
                .unitPrice(price)   // Why: 1주당 사 주는 가격
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        // Why: 이 기간에 증권사에서 응모해야 팔 수 있다. 끝나면 기회가 사라진다
        addSchedule(schedules, event, ScheduleKind.TENDER_PERIOD, dates.get(0), dates.get(1), true);
        if (dates.size() >= 3) {
            // Why: 결제일. 응모한 주식의 돈이 들어오는 날 (선택)
            addSchedule(schedules, event, ScheduleKind.PAYMENT, dates.get(2), null, false);
        }
        return new DetailResult(Grade.DECISION, event, schedules);
    }
}
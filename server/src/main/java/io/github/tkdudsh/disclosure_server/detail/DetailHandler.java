package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Why: 공시 종류마다 처리 방법이 다르다. 같은 모양(인터페이스)으로 만들면 서비스는 종류를 몰라도 된다
public interface DetailHandler {

    Set<String> formKeys();     // 맡는 서식키 (form-grades.csv의 첫 칸과 같아야 한다)

    String apiName();           // DART 상세 API 이름 (예: fricDecsn). 원문을 쓰는 처리기는 "document"

    DetailResult handle(Disclosure disclosure, DetailItem item);

    // Why: 날짜가 "-"(없음)인 일정은 저장하지 않는다. start_date는 NOT NULL이다
    default void addSchedule(List<EventSchedule> schedules, CorporateEvent event, ScheduleKind kind,
                             LocalDate start, LocalDate end, boolean actionRequired) {
        if (start == null) {
            return;
        }
        schedules.add(EventSchedule.builder()
                .event(event)
                .kind(kind)
                .startDate(start)
                .endDate(end)
                .actionRequired(actionRequired)
                .computed(false)        // Why: DART가 준 날짜다. 계산한 날짜(매수 마감일)는 2-7에서 만든다
                .build());
    }

    // Why: 대부분의 상세 API는 줄 목록 하나로 온다. 응답 모양이 다른 API(증권신고서)는
    //      처리기가 이 메서드를 덮어써서 같은 모양(줄 목록)으로 맞춰 준다
    default List<Map<String, String>> fetch(DartClient dartClient, String corpCode, LocalDate from, LocalDate to) {
        return dartClient.fetchDetail(apiName(), corpCode, from, to);
    }

    // 2-6f: 서비스가 부르는 입구. 기본은 회사 코드로 상세 API를 부른다 (기존 처리기는 그대로 동작)
    // Why: 원문을 읽는 처리기(배당)는 공시 번호가 필요해서 이 메서드를 덮어쓴다
    default List<Map<String, String>> fetchFor(DartClient dartClient, Disclosure disclosure,
                                               LocalDate from, LocalDate to) {
        return fetch(dartClient, disclosure.getCompany().getCorpCode(), from, to);
    }
}
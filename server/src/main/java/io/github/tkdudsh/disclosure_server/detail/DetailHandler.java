package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

// Why: 공시 종류마다 처리 방법이 다르다. 같은 모양(인터페이스)으로 만들면 서비스는 종류를 몰라도 된다
public interface DetailHandler {

    Set<String> formKeys();     // 맡는 서식키 (form-grades.csv의 첫 칸과 같아야 한다)

    String apiName();           // DART 상세 API 이름 (예: fricDecsn)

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
}
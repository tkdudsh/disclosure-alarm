package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.Grade;

import java.util.List;

// Why: 처리기가 만든 결과 세 가지(확정 등급, 사건, 일정)를 한 번에 돌려준다
public record DetailResult(
        Grade grade,
        CorporateEvent event,          // Why: 전환사채처럼 등급만 정하는 공시(2-6d)는 null
        List<EventSchedule> schedules
) {
    public static DetailResult gradeOnly(Grade grade) {
        return new DetailResult(grade, null, List.of());
    }
}
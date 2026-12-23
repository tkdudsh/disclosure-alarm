package io.github.tkdudsh.disclosure_server.controller.dto;

import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;

import java.time.LocalDate;

// Why: 일정 엔티티에는 사건 객체가 달려 있어 그대로 보내지 않고 화면에 필요한 값만 옮긴다
public record ScheduleResponse(
        ScheduleKind kind,
        LocalDate startDate,
        LocalDate endDate,        // Why: 하루짜리 일정은 null
        boolean actionRequired,   // Why: 앱에서 내가 해야 하는 일정을 강조할 수 있다
        boolean computed          // Why: true면 계산한 날짜라 앱에서 "예상"으로 보여 줘야 한다
) {

    public static ScheduleResponse of(EventSchedule s) {
        return new ScheduleResponse(s.getKind(), s.getStartDate(), s.getEndDate(),
                s.isActionRequired(), s.isComputed());
    }
}

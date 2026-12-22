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

// 2-6c: 회사분할결정
@Component
public class SplitHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(회사분할결정)", "회사분할결정");
    }

    @Override
    public String apiName() {
        return "cmpDvDecsn";
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        // Why: 상세 API에는 물적·인적을 알려 주는 칸도, 매수청구 기간 칸도 없다 (문장에만 있다)
        //      추측하지 않고 놓치지 않는 쪽(결정)을 고른다. 매수청구 기간은 2-6f 원문 읽기에서 다룬다
        Grade grade = Grade.DECISION;

        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.SPLIT)
                .grade(grade)
                .status(EventStatus.PLANNED)
                .groupKey("SPLIT:" + disclosure.getRceptNo())
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        addSchedule(schedules, event, ScheduleKind.MEETING, item.date("gmtsck_prd"), null, false);
        addSchedule(schedules, event, ScheduleKind.EFFECTIVE_DATE, item.date("dvdt"), null, false);
        // Why: 인적분할이면 존속회사가 감자를 하면서 신주배정 기준일·거래정지·재상장 일정이 생긴다 (abcr_ 칸)
        //      물적분할은 모두 "-"라 저장되지 않는다
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, item.date("abcr_nstkasstd"), null, true);
        addSchedule(schedules, event, ScheduleKind.TRADING_HALT,
                item.date("abcr_trspprpd_bgd"), item.date("abcr_trspprpd_edd"), true);
        addSchedule(schedules, event, ScheduleKind.LISTING, item.date("abcr_nstklstprd"), null, false);

        return new DetailResult(grade, event, schedules);
    }
}
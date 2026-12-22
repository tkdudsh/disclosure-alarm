package io.github.tkdudsh.disclosure_server.detail;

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
import java.util.Set;

// 2-6c: 회사합병결정
@Component
public class MergerHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(회사합병결정)", "회사합병결정");
    }

    @Override
    public String apiName() {
        return "cmpMgDecsn";
    }

    // Why: 등급은 "소액주주가 할 수 있는 일"로 정한다. 주식매수청구 기간이 있으면 반대하고 되팔지 결정해야 한다
    //      소규모합병처럼 기간이 없으면 내 주식에 할 일이 없어 안내로 둔다
    static Grade gradeOf(LocalDate appraisalStart) {
        return appraisalStart != null ? Grade.DECISION : Grade.INFO;
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        LocalDate appraisalStart = item.date("mgsc_aprskh_expd_bgd");
        boolean canDissent = appraisalStart != null;
        Grade grade = gradeOf(appraisalStart);

        // Why: 합병비율(mg_rt)은 회사마다 쓰는 문장이 달라 숫자로 뽑지 않는다. 원문(rawJson)에 남는다
        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.MERGER)
                .grade(grade)
                .status(EventStatus.PLANNED)
                .groupKey("MERGER:" + disclosure.getRceptNo())
                .unitPrice(item.number("aprskh_plnprc"))       // Why: 주식매수청구 예정가격. 되팔 때 받는 값
                .newShares(item.number("mgnstk_ostk_cnt"))     // Why: 합병으로 새로 생기는 보통주
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        // Why: 이날 주주여야 반대·매수청구를 할 수 있다. 매수청구가 없으면 알림만
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, item.date("mgsc_shddstd"), null, canDissent);
        // Why: 주총 전에 반대 의사를 알려야 나중에 매수청구를 할 수 있다
        addSchedule(schedules, event, ScheduleKind.OBJECTION_NOTICE,
                item.date("mgsc_mgop_rcpd_bgd"), item.date("mgsc_mgop_rcpd_edd"), canDissent);
        addSchedule(schedules, event, ScheduleKind.MEETING, item.date("mgsc_gmtsck_prd"), null, false);
        // Why: 이 기간을 놓치면 회사에 되팔 권리가 사라진다
        // Why: 이 기간을 놓치면 회사에 되팔 권리가 사라진다
        addSchedule(schedules, event, ScheduleKind.APPRAISAL_RIGHT,
                appraisalStart, item.date("mgsc_aprskh_expd_edd"), true);
        addSchedule(schedules, event, ScheduleKind.EFFECTIVE_DATE, item.date("mgsc_mgdt"), null, false);
        // Why: 내 주식이 다른 회사 주식으로 바뀌는 동안 팔 수 없다. 소멸회사에만 있다
        addSchedule(schedules, event, ScheduleKind.TRADING_HALT,
                item.date("mgsc_trspprpd_bgd"), item.date("mgsc_trspprpd_edd"), true);
        addSchedule(schedules, event, ScheduleKind.LISTING, item.date("mgsc_nstklstprd"), null, false);

        return new DetailResult(grade, event, schedules);
    }
}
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

// 2-6c: 주식교환·이전결정. 합병과 칸 구조가 같고 앞말만 다르다 (mgsc_ → extrsc_)
// Why: 합병 처리기와 비슷하지만 따로 둔다. 같은 모양이 세 번째로 생기면 그때 합친다
@Component
public class StockExchangeHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(주식교환이전결정)", "주식교환이전결정");
    }

    @Override
    public String apiName() {
        return "stkExtrDecsn";
    }

    // Why: 합병과 같은 규칙. 되팔 수 있는 기간이 있으면 소액주주가 결정할 일이 있다
    static Grade gradeOf(LocalDate appraisalStart) {
        return appraisalStart != null ? Grade.DECISION : Grade.INFO;
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        LocalDate appraisalStart = item.date("extrsc_aprskh_expd_bgd");
        boolean canDissent = appraisalStart != null;
        Grade grade = gradeOf(appraisalStart);

        // Why: 교환비율(extr_rt)과 현금교부 금액은 문장 안에 있어 원문(rawJson)에만 남긴다
        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.STOCK_EXCHANGE)
                .grade(grade)
                .status(EventStatus.PLANNED)
                .groupKey("STOCK_EXCHANGE:" + disclosure.getRceptNo())
                .unitPrice(item.number("aprskh_plnprc"))   // Why: 주식매수청구 예정가격
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, item.date("extrsc_shddstd"), null, canDissent);
        addSchedule(schedules, event, ScheduleKind.OBJECTION_NOTICE,
                item.date("extrsc_extrop_rcpd_bgd"), item.date("extrsc_extrop_rcpd_edd"), canDissent);
        addSchedule(schedules, event, ScheduleKind.MEETING, item.date("extrsc_gmtsck_prd"), null, false);
        addSchedule(schedules, event, ScheduleKind.APPRAISAL_RIGHT,
                appraisalStart, item.date("extrsc_aprskh_expd_edd"), true);
        // Why: 교환일. 완전자회사 주주는 이날 주식이 모회사 주식이나 현금으로 바뀐다
        addSchedule(schedules, event, ScheduleKind.EFFECTIVE_DATE, item.date("extrsc_extrdt"), null, false);
        addSchedule(schedules, event, ScheduleKind.TRADING_HALT,
                item.date("extrsc_trspprpd_bgd"), item.date("extrsc_trspprpd_edd"), true);
        addSchedule(schedules, event, ScheduleKind.LISTING, item.date("extrsc_nstklstprd"), null, false);

        return new DetailResult(grade, event, schedules);
    }
}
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

// 2-6d: 영업양도결정
@Component
public class BusinessTransferHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(영업양도결정)", "영업양도결정");
    }

    @Override
    public String apiName() {
        return "bsnTrfDecsn";
    }

    // Why: 매수청구 기간 칸은 없지만 매수청구 가격이 있으면 반대하고 되팔 권리가 있다는 뜻이다
    static Grade gradeOf(Long appraisalPrice) {
        return appraisalPrice != null ? Grade.DECISION : Grade.INFO;
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        Long appraisalPrice = item.number("aprskh_plnprc");
        Grade grade = gradeOf(appraisalPrice);

        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.BUSINESS_TRANSFER)
                .grade(grade)
                .status(EventStatus.PLANNED)
                .groupKey("BUSINESS_TRANSFER:" + disclosure.getRceptNo())
                .unitPrice(appraisalPrice)   // Why: 주식매수청구 예정가격
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        addSchedule(schedules, event, ScheduleKind.MEETING, item.date("gmtsck_prd"), null, false);
        // Why: 양도기준일. 이날부터 그 사업이 다른 회사 것이 된다
        addSchedule(schedules, event, ScheduleKind.EFFECTIVE_DATE, item.date("trf_prd_trf_std"), null, false);
        return new DetailResult(grade, event, schedules);
    }
}
package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.springframework.stereotype.Component;

import java.time.LocalDate;                     // 2-6f
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// 2-6d: 영업양도결정
@Component
public class BusinessTransferHandler implements DetailHandler {

    // 2-6f: 상법 제374조의2. 주총 결의일부터 20일 안에 매수청구를 해야 한다
    static final int APPRAISAL_DAYS = 20;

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
        LocalDate meeting = item.date("gmtsck_prd");                                    // 2-6f
        addSchedule(schedules, event, ScheduleKind.MEETING, meeting, null, false);

        // 2-6f: 매수청구 기간은 원문에도 날짜가 없고 "주총 결의일부터 20일 이내"라는 문장만 있다
        // Why: 주총일은 예정일이라 바뀔 수 있다. 계산한 값임을 표시해 앱에서 "예상"으로 보여 준다
        // Why: addSchedule은 computed를 false로 넣는다. 계산값이라 직접 만든다
        if (appraisalPrice != null && meeting != null) {
            schedules.add(EventSchedule.builder()
                    .event(event)
                    .kind(ScheduleKind.APPRAISAL_RIGHT)
                    .startDate(meeting)
                    .endDate(meeting.plusDays(APPRAISAL_DAYS))
                    .actionRequired(true)    // Why: 이 기간을 놓치면 되팔 권리가 사라진다
                    .computed(true)
                    .build());
        }

        // Why: 양도기준일. 이날부터 그 사업이 다른 회사 것이 된다
        addSchedule(schedules, event, ScheduleKind.EFFECTIVE_DATE, item.date("trf_prd_trf_std"), null, false);
        return new DetailResult(grade, event, schedules);
    }
}
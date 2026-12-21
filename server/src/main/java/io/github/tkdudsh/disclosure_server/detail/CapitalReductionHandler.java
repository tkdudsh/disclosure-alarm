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

@Component
public class CapitalReductionHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(감자결정)", "감자결정");
    }

    @Override
    public String apiName() {
        return "crDecsn";       // 감자 결정
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.CAPITAL_REDUCTION)
                .grade(Grade.RISK)                  // Why: 유상·무상을 규칙으로 정확히 가를 수 없다. 위험하면 위험으로 둔다
                .status(EventStatus.PLANNED)        // Why: 주주총회 승인 전이다
                .groupKey("CAPITAL_REDUCTION:" + disclosure.getRceptNo())
                .ratio(item.decimal("cr_rt_ostk"))             // 감자비율(%)
                .prevShares(item.number("bfcr_tisstk_ostk"))   // 감자 전 보통주 수
                .newShares(item.number("atcr_tisstk_ostk"))    // 감자 후 보통주 수
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        addSchedule(schedules, event, ScheduleKind.MEETING, item.date("crsc_gmtsck_prd"), null, false);
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, item.date("cr_std"), null, true);
        // Why: 정지 기간에는 팔 수 없다. 꼭 미리 알려야 해서 actionRequired = true
        addSchedule(schedules, event, ScheduleKind.TRADING_HALT,
                item.date("crsc_trspprpd_bgd"), item.date("crsc_trspprpd_edd"), true);
        addSchedule(schedules, event, ScheduleKind.LISTING, item.date("crsc_nstklstprd"), null, false);

        return new DetailResult(Grade.RISK, event, schedules);
    }
}
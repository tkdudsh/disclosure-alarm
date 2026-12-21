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

// Why: @Component라서 Spring이 만들고, 상세 처리 서비스의 처리기 목록에 자동으로 들어간다
@Component
public class BonusIssueHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(무상증자결정)");
    }

    @Override
    public String apiName() {
        return "fricDecsn";     // 무상증자 결정
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.BONUS_ISSUE)
                .grade(Grade.INFO)                  // Why: 주주가 할 일이 없다. 주식이 저절로 늘어난다
                .status(EventStatus.CONFIRMED)      // Why: 이사회 결정이라 확정이다 (유상증자 발행가처럼 바뀌는 값이 없다)
                .groupKey("BONUS_ISSUE:" + disclosure.getRceptNo())   // Why: 원래 공시 접수번호로 사건을 구분한다. 정정 연결은 2-6e
                .ratio(item.decimal("nstk_ascnt_ps_ostk"))   // 1주당 신주배정 주식수 (보통주)
                .newShares(item.number("nstk_ostk_cnt"))       // 새로 발행하는 보통주 수
                .prevShares(item.number("bfic_tisstk_ostk"))   // 증자 전 보통주 총수
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        // Why: 기준일에 주식을 갖고 있어야 새 주식을 받는다. 시작일·D-1·당일에 알린다
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, item.date("nstk_asstd"), null, true);
        // Why: 새 주식이 계좌에 들어와 팔 수 있게 되는 날. 당일에만 알린다
        addSchedule(schedules, event, ScheduleKind.LISTING, item.date("nstk_lstprd"), null, false);

        return new DetailResult(Grade.INFO, event, schedules);
    }
}
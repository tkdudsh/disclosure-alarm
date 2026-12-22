package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// 2-6d: 전환사채권발행결정
@Component
public class ConvertibleBondHandler implements DetailHandler {

    // Why: 사용자가 정한 기준. 주식 수가 20% 이상 늘 수 있으면 내 지분이 5분의 1 넘게 줄 수 있다
    static final BigDecimal RISK_DILUTION_PCT = new BigDecimal("20");

    @Override
    public Set<String> formKeys() {
        return Set.of("주요사항보고서(전환사채권발행결정)");
    }

    @Override
    public String apiName() {
        return "cvbdIsDecsn";
    }

    // Why: 공모·주주배정이면 나도 청약할 수 있어 결정할 일이 있다
    //      사모면 청약은 못 하지만 희석이 크면 위험하다. 모르는 값은 추측하지 않는다
    static Grade gradeOf(String method, BigDecimal dilutionPct) {
        if (method == null) {
            throw new IllegalStateException("사채 발행방법이 비어 있음");
        }
        if (method.contains("사모")) {
            if (dilutionPct == null) {
                throw new IllegalStateException("사모 사채의 희석 비율이 비어 있음");
            }
            return dilutionPct.compareTo(RISK_DILUTION_PCT) >= 0 ? Grade.RISK : Grade.INFO;
        }
        if (method.contains("공모") || method.contains("주주배정") || method.contains("주주우선")) {
            return Grade.DECISION;
        }
        throw new IllegalStateException("처음 보는 사채 발행방법: " + method);
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        String method = item.text("bdis_mthn");
        BigDecimal dilution = item.decimal("cvisstk_tisstk_vs");
        Grade grade = gradeOf(method, dilution);

        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.CONVERTIBLE_BOND)
                .grade(grade)
                .status(EventStatus.PLANNED)
                .groupKey("CONVERTIBLE_BOND:" + disclosure.getRceptNo())
                .ratio(dilution)                               // Why: 발행주식 총수 대비 늘어날 수 있는 비율(%)
                .unitPrice(item.number("cv_prc"))              // Why: 전환가액. 주가가 이보다 높으면 전환이 몰린다
                .newShares(item.number("cvisstk_cnt"))         // Why: 전환되면 새로 생기는 주식 수
                .rawJson(item.rawJson())
                .build();

        List<EventSchedule> schedules = new ArrayList<>();
        // Why: 사모는 내가 청약할 수 없어 일정을 만들지 않는다
        if (grade == Grade.DECISION) {
            addSchedule(schedules, event, ScheduleKind.SUBSCRIPTION, item.date("sbd"), null, true);
        }
        // Why: 이 기간부터 새 주식이 시장에 나올 수 있다. 내가 할 일은 없어 알림만
        addSchedule(schedules, event, ScheduleKind.CONVERSION,
                item.date("cvrqpd_bgd"), item.date("cvrqpd_edd"), false);

        return new DetailResult(grade, event, schedules);
    }
}
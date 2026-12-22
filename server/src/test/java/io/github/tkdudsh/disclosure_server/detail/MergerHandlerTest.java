package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class MergerHandlerTest {

    private final MergerHandler handler = new MergerHandler();

    // Why: 실제 응답의 일정 칸은 전부 넣는다. 값이 "-"인 칸도 있어야 "상세 API에 없는 칸" 오류가 안 난다
    private Map<String, String> blank() {
        Map<String, String> f = new HashMap<>();
        for (String key : List.of("aprskh_plnprc", "mgnstk_ostk_cnt", "mgsc_shddstd",
                "mgsc_mgop_rcpd_bgd", "mgsc_mgop_rcpd_edd", "mgsc_gmtsck_prd",
                "mgsc_aprskh_expd_bgd", "mgsc_aprskh_expd_edd", "mgsc_mgdt",
                "mgsc_trspprpd_bgd", "mgsc_trspprpd_edd", "mgsc_nstklstprd")) {
            f.put(key, "-");
        }
        return f;
    }

    // Why: 샘표(소멸회사) 20261221000285
    private DetailItem sempio() {
        Map<String, String> f = blank();
        f.put("aprskh_plnprc", "61,707");
        f.put("mgnstk_ostk_cnt", "4,208,546");
        f.put("mgsc_shddstd", "2026년 12월 21일");
        f.put("mgsc_mgop_rcpd_bgd", "2027년 01월 07일");
        f.put("mgsc_mgop_rcpd_edd", "2027년 01월 21일");
        f.put("mgsc_gmtsck_prd", "2027년 01월 22일");
        f.put("mgsc_aprskh_expd_bgd", "2027년 01월 22일");
        f.put("mgsc_aprskh_expd_edd", "2027년 02월 11일");
        f.put("mgsc_mgdt", "2027년 03월 01일");
        f.put("mgsc_trspprpd_bgd", "2027년 02월 25일");
        f.put("mgsc_trspprpd_edd", "2027년 03월 16일");
        f.put("mgsc_nstklstprd", "2027년 03월 17일");
        return new DetailItem(f, "{}");
    }

    // Why: CS 소규모합병 20261221000108
    private DetailItem cs() {
        Map<String, String> f = blank();
        f.put("mgsc_shddstd", "2027년 01월 05일");
        f.put("mgsc_mgop_rcpd_bgd", "2027년 01월 05일");
        f.put("mgsc_mgop_rcpd_edd", "2027년 01월 19일");
        f.put("mgsc_mgdt", "2027년 02월 28일");
        return new DetailItem(f, "{}");
    }

    private EventSchedule find(DetailResult r, ScheduleKind kind) {
        return r.schedules().stream().filter(s -> s.getKind() == kind).findFirst().orElseThrow();
    }

    @Test
    void 매수청구가_있으면_결정() {
        DetailResult r = handler.handle(Disclosure.builder().rceptNo("20261221000285").build(), sempio());

        assertThat(r.grade()).isEqualTo(Grade.DECISION);
        assertThat(r.event().getUnitPrice()).isEqualTo(61_707L);
        assertThat(r.event().getNewShares()).isEqualTo(4_208_546L);
        assertThat(r.schedules()).hasSize(7);

        EventSchedule appraisal = find(r, ScheduleKind.APPRAISAL_RIGHT);   // 2-6c: 기존 이름을 쓴다
        assertThat(appraisal.getStartDate()).isEqualTo(LocalDate.of(2027, 1, 22));
        assertThat(appraisal.getEndDate()).isEqualTo(LocalDate.of(2027, 2, 11));
        assertThat(appraisal.isActionRequired()).isTrue();
        assertThat(find(r, ScheduleKind.TRADING_HALT).getEndDate()).isEqualTo(LocalDate.of(2027, 3, 16));
        assertThat(find(r, ScheduleKind.RECORD_DATE).isActionRequired()).isTrue();
    }

    @Test
    void 소규모합병은_안내() {
        DetailResult r = handler.handle(Disclosure.builder().rceptNo("20261221000108").build(), cs());

        assertThat(r.grade()).isEqualTo(Grade.INFO);
        assertThat(r.event().getUnitPrice()).isNull();
        // Why: 기준일·반대의사 기간·합병기일만 남는다. 매수청구가 없어서 행동 필요도 아니다
        assertThat(r.schedules()).hasSize(3);
        assertThat(find(r, ScheduleKind.RECORD_DATE).isActionRequired()).isFalse();
        assertThat(find(r, ScheduleKind.OBJECTION_NOTICE).isActionRequired()).isFalse();
    }
}
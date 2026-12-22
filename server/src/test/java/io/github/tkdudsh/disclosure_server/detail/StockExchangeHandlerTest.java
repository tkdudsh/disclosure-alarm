package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class StockExchangeHandlerTest {

    private final StockExchangeHandler handler = new StockExchangeHandler();

    // Why: SK의 SK에코플랜트 주식교환 20261217000592. SK는 완전모회사(소규모)라 매수청구가 없다
    private DetailItem sk() {
        Map<String, String> f = new HashMap<>();
        for (String key : List.of("aprskh_plnprc", "extrsc_shddstd", "extrsc_extrop_rcpd_bgd",
                "extrsc_extrop_rcpd_edd", "extrsc_gmtsck_prd", "extrsc_aprskh_expd_bgd",
                "extrsc_aprskh_expd_edd", "extrsc_extrdt", "extrsc_trspprpd_bgd",
                "extrsc_trspprpd_edd", "extrsc_nstklstprd")) {
            f.put(key, "-");
        }
        f.put("extrsc_shddstd", "2026년 12월 17일");
        f.put("extrsc_extrop_rcpd_bgd", "2026년 12월 17일");
        f.put("extrsc_extrop_rcpd_edd", "2026년 12월 31일");
        f.put("extrsc_gmtsck_prd", "2027년 01월 04일");
        f.put("extrsc_extrdt", "2027년 02월 05일");
        return new DetailItem(f, "{}");
    }

    @Test
    void 완전모회사_소규모교환은_안내() {
        DetailResult r = handler.handle(Disclosure.builder().rceptNo("20261217000592").build(), sk());

        assertThat(r.grade()).isEqualTo(Grade.INFO);
        // Why: 기준일·반대의사 기간·주총·교환일. 매수청구·거래정지·상장은 "-"라 빠진다
        assertThat(r.schedules()).extracting(s -> s.getKind()).containsExactly(
                ScheduleKind.RECORD_DATE, ScheduleKind.OBJECTION_NOTICE,
                ScheduleKind.MEETING, ScheduleKind.EFFECTIVE_DATE);
    }

    @Test
    void 매수청구가_있으면_결정() {
        assertThat(StockExchangeHandler.gradeOf(LocalDate.of(2027, 1, 5))).isEqualTo(Grade.DECISION);
        assertThat(StockExchangeHandler.gradeOf(null)).isEqualTo(Grade.INFO);
    }
}
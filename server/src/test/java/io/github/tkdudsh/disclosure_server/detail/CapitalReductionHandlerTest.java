package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CapitalReductionHandlerTest {

    @Test
    void 비츠로시스_감자() {
        // Why: 0단계 확인 결과 5의 실제 값 (3주 → 1주 병합)
        Map<String, String> fields = new HashMap<>();
        fields.put("cr_rt_ostk", "66.67");
        fields.put("bfcr_tisstk_ostk", "13,390,616");
        fields.put("atcr_tisstk_ostk", "4,463,538");
        fields.put("crsc_gmtsck_prd", "2026년 12월 02일");
        fields.put("cr_std", "2026년 12월 17일");
        fields.put("crsc_trspprpd_bgd", "2026년 12월 16일");
        fields.put("crsc_trspprpd_edd", "2027년 01월 11일");
        fields.put("crsc_nstklstprd", "2027년 01월 12일");

        DetailResult result = new CapitalReductionHandler().handle(
                Disclosure.builder().rceptNo("20261209000001").build(), new DetailItem(fields, "{}"));

        assertThat(result.grade()).isEqualTo(Grade.RISK);
        assertThat(result.event().getPrevShares()).isEqualTo(13_390_616L);
        assertThat(result.event().getNewShares()).isEqualTo(4_463_538L);
        assertThat(result.schedules()).hasSize(4);

        EventSchedule halt = result.schedules().stream()
                .filter(s -> s.getKind() == ScheduleKind.TRADING_HALT)
                .findFirst().orElseThrow();
        assertThat(halt.getStartDate()).isEqualTo(LocalDate.of(2026, 12, 16));
        assertThat(halt.getEndDate()).isEqualTo(LocalDate.of(2027, 1, 11));
        assertThat(halt.isActionRequired()).isTrue();
    }
}
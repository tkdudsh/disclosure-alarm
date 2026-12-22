package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessTransferHandlerTest {

    @Test
    void 아티스트컴퍼니_실제값() {
        Map<String, String> f = new HashMap<>();
        f.put("aprskh_plnprc", "2,634");
        f.put("gmtsck_prd", "2026년 09월 02일");
        f.put("trf_prd_trf_std", "2026년 12월 24일");

        DetailResult r = new BusinessTransferHandler().handle(
                Disclosure.builder().rceptNo("20261221000378").build(), new DetailItem(f, "{}"));

        assertThat(r.grade()).isEqualTo(Grade.DECISION);
        assertThat(r.event().getUnitPrice()).isEqualTo(2_634L);
        assertThat(r.schedules()).extracting(s -> s.getKind())
                .containsExactly(ScheduleKind.MEETING, ScheduleKind.EFFECTIVE_DATE);
        assertThat(r.schedules().get(1).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 24));
    }

    @Test
    void 매수청구가격이_없으면_안내() {
        assertThat(BusinessTransferHandler.gradeOf(null)).isEqualTo(Grade.INFO);
    }
}
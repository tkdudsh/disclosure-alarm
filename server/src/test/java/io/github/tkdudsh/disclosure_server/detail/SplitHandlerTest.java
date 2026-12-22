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

class SplitHandlerTest {

    private final SplitHandler handler = new SplitHandler();

    // Why: 금양 물적분할 20261207000164. 감자 칸(abcr_)은 모두 "-"
    private DetailItem kumyang() {
        Map<String, String> f = new HashMap<>();
        for (String key : List.of("gmtsck_prd", "dvdt", "abcr_nstkasstd",
                "abcr_trspprpd_bgd", "abcr_trspprpd_edd", "abcr_nstklstprd")) {
            f.put(key, "-");
        }
        f.put("gmtsck_prd", "2026년 10월 19일");
        f.put("dvdt", "2027년 01월 06일");
        return new DetailItem(f, "{}");
    }

    @Test
    void 분할은_항상_결정() {
        DetailResult r = handler.handle(Disclosure.builder().rceptNo("20261207000164").build(), kumyang());

        assertThat(r.grade()).isEqualTo(Grade.DECISION);
        assertThat(r.schedules()).extracting(s -> s.getKind())
                .containsExactly(ScheduleKind.MEETING, ScheduleKind.EFFECTIVE_DATE);
        assertThat(r.schedules().get(1).getStartDate()).isEqualTo(LocalDate.of(2027, 1, 6));
    }
}
package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class BonusIssueHandlerTest {

    private final BonusIssueHandler handler = new BonusIssueHandler();

    @Test
    void HLB이노베이션_무상증자() {
        // Why: 2026-12-03 실제 공시 값. 신주는 일정이 없는 칸("-")도 넣어서 건너뛰는지 본다
        Map<String, String> fields = new HashMap<>();
        fields.put("rcept_no", "20261203000001");
        fields.put("nstk_ostk_cnt", "1,731,906");
        fields.put("bfic_tisstk_ostk", "34,645,068");
        fields.put("nstk_asstd", "2026년 12월 18일");
        fields.put("nstk_ascnt_ps_ostk", "0.05");
        fields.put("nstk_lstprd", "2027년 01월 08일");

        Disclosure disclosure = Disclosure.builder().rceptNo("20261203000001").build();

        DetailResult result = handler.handle(disclosure, new DetailItem(fields, "{}"));

        assertThat(result.grade()).isEqualTo(Grade.INFO);
        assertThat(result.event().getType()).isEqualTo(EventType.BONUS_ISSUE);
        assertThat(result.event().getRatio()).isEqualByComparingTo("0.05");
        assertThat(result.event().getNewShares()).isEqualTo(1_731_906L);
        assertThat(result.event().getPrevShares()).isEqualTo(34_645_068L);
        assertThat(result.event().getGroupKey()).isEqualTo("BONUS_ISSUE:20261203000001");

        assertThat(result.schedules()).hasSize(2);
        EventSchedule record = result.schedules().get(0);
        assertThat(record.getKind()).isEqualTo(ScheduleKind.RECORD_DATE);
        assertThat(record.getStartDate()).isEqualTo(LocalDate.of(2026, 12, 18));
        assertThat(record.isActionRequired()).isTrue();
        assertThat(result.schedules().get(1).getStartDate()).isEqualTo(LocalDate.of(2027, 1, 8));
    }

    @Test
    void 상장일이_없으면_일정을_만들지_않는다() {
        Map<String, String> fields = new HashMap<>();
        fields.put("nstk_ostk_cnt", "100");
        fields.put("bfic_tisstk_ostk", "100");
        fields.put("nstk_asstd", "2026년 12월 18일");
        fields.put("nstk_ascnt_ps_ostk", "1");
        fields.put("nstk_lstprd", "-");

        DetailResult result = handler.handle(
                Disclosure.builder().rceptNo("1").build(), new DetailItem(fields, "{}"));

        assertThat(result.schedules()).hasSize(1);
    }
}
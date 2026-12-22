package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;   // 2-6f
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
        // 2-6f: 주총 → 매수청구 → 양도기준일 순서
        assertThat(r.schedules()).extracting(s -> s.getKind())
                .containsExactly(ScheduleKind.MEETING, ScheduleKind.APPRAISAL_RIGHT, ScheduleKind.EFFECTIVE_DATE);

        // 2-6f: 매수청구 기간은 주총일 ~ 주총일+20일로 계산한 값
        EventSchedule appraisal = r.schedules().get(1);
        assertThat(appraisal.getStartDate()).isEqualTo(LocalDate.of(2026, 9, 2));
        assertThat(appraisal.getEndDate()).isEqualTo(LocalDate.of(2026, 9, 22));   // Why: 9/2 + 20일
        assertThat(appraisal.isActionRequired()).isTrue();    // Why: 놓치면 되팔 권리가 사라진다
        assertThat(appraisal.isComputed()).isTrue();          // Why: 공시에 적힌 날짜가 아니라 계산한 값

        // 2-6f: 양도기준일은 이제 세 번째(index 2)
        assertThat(r.schedules().get(2).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 24));
    }

    // 2-6f: 주총일이 없으면 기간을 추측하지 않는다
    @Test
    void 주총일이_없으면_매수청구_기간을_만들지_않는다() {
        Map<String, String> f = new HashMap<>();
        f.put("aprskh_plnprc", "2,634");
        f.put("gmtsck_prd", "-");    // 2-6f-2 Why: DART는 빈 값을 칸을 빼지 않고 "-"로 준다
        f.put("trf_prd_trf_std", "2026년 12월 24일");

        DetailResult r = new BusinessTransferHandler().handle(
                Disclosure.builder().rceptNo("TEST").build(), new DetailItem(f, "{}"));

        assertThat(r.schedules()).extracting(s -> s.getKind())
                .containsExactly(ScheduleKind.EFFECTIVE_DATE);
    }

    @Test
    void 매수청구가격이_없으면_안내() {
        assertThat(BusinessTransferHandler.gradeOf(null)).isEqualTo(Grade.INFO);
    }
}
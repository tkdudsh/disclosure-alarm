package io.github.tkdudsh.disclosure_server.detail;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DetailItemTest {

    private DetailItem item() {
        Map<String, String> fields = new HashMap<>();   // Why: Map.of()는 null 값을 넣을 수 없어서 HashMap을 쓴다
        fields.put("nstk_asstd", "2026년 12월 18일");
        fields.put("nstk_ostk_cnt", "1,731,906");
        fields.put("nstk_dlprd", "-");
        fields.put("empty", null);
        return new DetailItem(fields, "{}");
    }

    @Test
    void 칸이_없으면_오류() {
        assertThatThrownBy(() -> item().date("nstk_asstdd"))     // 일부러 오타
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("nstk_asstdd");
    }

    @Test
    void 하이픈과_null은_값_없음() {
        assertThat(item().date("nstk_dlprd")).isNull();
        assertThat(item().text("empty")).isNull();
    }

    @Test
    void 날짜와_숫자를_바꾼다() {
        assertThat(item().date("nstk_asstd")).isEqualTo(LocalDate.of(2026, 12, 18));
        assertThat(item().number("nstk_ostk_cnt")).isEqualTo(1_731_906L);
    }
    @Test
    void 기간을_시작과_끝으로_나눈다() {
        Map<String, String> fields = new HashMap<>();
        fields.put("sbd", "2027년 01월 21일 ~ 2027년 01월 22일");
        fields.put("one", "2027년 01월 29일");
        DetailItem item = new DetailItem(fields, "{}");

        assertThat(item.periodStart("sbd")).isEqualTo(LocalDate.of(2027, 1, 21));
        assertThat(item.periodEnd("sbd")).isEqualTo(LocalDate.of(2027, 1, 22));
        assertThat(item.periodEnd("one")).isNull();      // Why: 하루짜리는 끝날이 없다
    }
}
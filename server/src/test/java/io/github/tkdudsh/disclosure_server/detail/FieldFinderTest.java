package io.github.tkdudsh.disclosure_server.detail;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FieldFinderTest {

    @Test
    void 띄어쓰기가_달라도_같은_칸() {
        Map<String, String> f = Map.of("공개매수 기간", "2026. 12. 03. - 2026. 12. 22.");
        assertThat(FieldFinder.find(f, "공개매수기간")).isEqualTo("2026. 12. 03. - 2026. 12. 22.");
    }

    @Test
    void 후보_이름_중_하나만_있어도_찾는다() {
        Map<String, String> f = Map.of("1주당 배당금(원)|보통주", "150");
        assertThat(FieldFinder.find(f, "1주당 배당금(원)|보통주식", "1주당 배당금(원)|보통주")).isEqualTo("150");
    }

    @Test
    void 빈값과_하이픈은_없는_것으로_본다() {
        Map<String, String> f = Map.of("배당금지급 예정일자", "-");
        assertThat(FieldFinder.find(f, "배당금지급 예정일자")).isNull();
        assertThatThrownBy(() -> FieldFinder.require(f, "배당금지급 예정일자"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 상식_검사() {
        LocalDate filed = LocalDate.of(2027, 2, 10);
        // Why: 결산배당. 기준일이 공시일보다 앞서도 통과해야 한다
        assertThat(SanityCheck.nearFiling(LocalDate.of(2026, 12, 31), filed, "기준일"))
                .isEqualTo(LocalDate.of(2026, 12, 31));
        assertThatThrownBy(() -> SanityCheck.nearFiling(LocalDate.of(2029, 1, 1), filed, "기준일"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> SanityCheck.positive(0L, "배당금"))
                .isInstanceOf(IllegalStateException.class);
    }
}
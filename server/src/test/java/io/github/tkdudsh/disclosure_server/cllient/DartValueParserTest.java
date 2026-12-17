package io.github.tkdudsh.disclosure_server.cllient;

import io.github.tkdudsh.disclosure_server.client.DartValueParser;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Why: @SpringBootTest가 없다. 메서드만 검사하는 단위 테스트라 DB·인터넷 없이 바로 끝난다
class DartValueParserTest {

    @Test
    void 목록API_날짜를_바꾼다() {
        assertThat(DartValueParser.parseDate("20261216")).isEqualTo(LocalDate.of(2026, 12, 16));
    }

    @Test
    void 상세API_한글_날짜를_바꾼다() {
        assertThat(DartValueParser.parseDate("2026년 12월 16일")).isEqualTo(LocalDate.of(2026, 12, 16));
    }

    @Test
    void 한자리_월일도_바꾼다() {
        assertThat(DartValueParser.parseDate("2027년 1월 5일")).isEqualTo(LocalDate.of(2027, 1, 5));
    }

    @Test
    void 기간이면_첫_날짜를_잡는다() {
        // Why: 한솔아이원스 청약일 실제 값. 시작·끝 분리는 2-6에서 한다
        assertThat(DartValueParser.parseDate("2027년 01월 21일 ~ 2027년 01월 22일"))
                .isEqualTo(LocalDate.of(2027, 1, 21));
    }

    @Test
    void 원문_하이픈_날짜를_바꾼다() {
        assertThat(DartValueParser.parseDate("2026-12-31")).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    @Test
    void 값이_없으면_null() {
        assertThat(DartValueParser.parseDate("-")).isNull();
        assertThat(DartValueParser.parseLong("-")).isNull();
        assertThat(DartValueParser.parseLong("")).isNull();
        assertThat(DartValueParser.parseLong(null)).isNull();
    }

    @Test
    void 쉼표가_있는_숫자를_바꾼다() {
        assertThat(DartValueParser.parseLong("6,579,000")).isEqualTo(6_579_000L);
    }

    @Test
    void 비율을_오차_없이_바꾼다() {
        // Why: BigDecimal은 isEqualTo 대신 isEqualByComparingTo로 비교한다 (0.50과 0.5를 같게 본다)
        assertThat(DartValueParser.parseDecimal("0.3887386")).isEqualByComparingTo("0.3887386");
    }

    @Test
    void 모르는_날짜_형식은_오류() {
        assertThatThrownBy(() -> DartValueParser.parseDate("12/16/2026"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
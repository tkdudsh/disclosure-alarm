package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Grade;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RightsOfferingHandlerTest {

    @ParameterizedTest
    @CsvSource({
            "주주배정증자, DECISION",
            "주주배정후 실권주 일반공모, DECISION",   // Why: 일반공모가 들어 있어도 주주배정이 먼저다
            "주주우선공모증자, DECISION",
            "제3자배정증자, INFO",
            "일반공모증자, INFO"
    })
    void 증자_방식으로_등급을_정한다(String method, Grade expected) {
        assertThat(RightsOfferingHandler.gradeOf(method)).isEqualTo(expected);
    }

    @Test
    void 처음_보는_방식은_오류() {
        assertThatThrownBy(() -> RightsOfferingHandler.gradeOf("기타"))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("기타");
    }
}
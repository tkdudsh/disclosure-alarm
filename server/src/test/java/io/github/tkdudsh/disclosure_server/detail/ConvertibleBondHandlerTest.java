package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConvertibleBondHandlerTest {

    private final ConvertibleBondHandler handler = new ConvertibleBondHandler();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "사모|82.37|RISK",                       // KS인더스트리
            "사모|20.00|RISK",                       // Why: 경계값. 20%는 위험에 들어간다
            "사모|16.81|INFO",                       // 코미코
            "주주배정후 실권주 일반공모|10|DECISION",
            "공모|50|DECISION"
    })
    void 등급_규칙(String method, String dilution, Grade expected) {
        assertThat(ConvertibleBondHandler.gradeOf(method, new BigDecimal(dilution))).isEqualTo(expected);
    }

    @Test
    void 모르는_값은_추측하지_않는다() {
        assertThatThrownBy(() -> ConvertibleBondHandler.gradeOf("사모", null))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ConvertibleBondHandler.gradeOf("기타", BigDecimal.ONE))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void KS인더스트리_실제값() {
        Map<String, String> f = new HashMap<>();
        f.put("bdis_mthn", "사모");
        f.put("cvisstk_tisstk_vs", "82.37");
        f.put("cv_prc", "842");
        f.put("cvisstk_cnt", "8,313,539");
        f.put("sbd", "2026년 10월 02일");
        f.put("cvrqpd_bgd", "2028년 06월 24일");
        f.put("cvrqpd_edd", "2029년 11월 23일");

        DetailResult r = handler.handle(Disclosure.builder().rceptNo("20261221000389").build(),
                new DetailItem(f, "{}"));

        assertThat(r.grade()).isEqualTo(Grade.RISK);
        assertThat(r.event().getUnitPrice()).isEqualTo(842L);
        assertThat(r.event().getNewShares()).isEqualTo(8_313_539L);
        // Why: 사모라 청약 일정은 없고 전환 기간만 있다
        assertThat(r.schedules()).extracting(s -> s.getKind()).containsExactly(ScheduleKind.CONVERSION);
        assertThat(r.schedules().get(0).getStartDate()).isEqualTo(LocalDate.of(2028, 6, 24));
    }
}
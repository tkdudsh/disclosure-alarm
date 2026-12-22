package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DividendHandlerTest {

    @Test
    void 현금배당_코윈로보틱스() {
        // Why: DocumentTable이 만드는 키 모양 그대로
        Map<String, String> f = new HashMap<>();
        f.put("승인기관", "주주총회");
        f.put("1주당 배당금(원)|보통주식", "150");
        f.put("시가배당률(%)|보통주식", "1.4");
        f.put("배당기준일", "2026-12-31");
        f.put("주주총회 예정일자", "-");
        f.put("배당금지급 예정일자", "-");

        DetailResult r = new CashDividendHandler().handle(
                Disclosure.builder().rceptNo("20261221900161").build(), new DetailItem(f, "{}"));

        assertThat(r.event().getUnitPrice()).isEqualTo(150L);
        assertThat(r.event().getRatio()).isEqualByComparingTo("1.4");
        assertThat(r.event().getStatus()).isEqualTo(EventStatus.PLANNED);   // Why: 주총 승인 전
        // Why: 주총일·지급일이 "-"라 기준일만 남는다
        assertThat(r.schedules()).extracting(s -> s.getKind()).containsExactly(ScheduleKind.RECORD_DATE);
        assertThat(r.schedules().get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    @Test
    void 주식배당_코윈로보틱스() {
        Map<String, String> f = new HashMap<>();
        f.put("1주당 배당주식수 (주)|보통주식", "0.03");
        f.put("배당주식총수 (주)|보통주식", "342,278");
        f.put("발행주식총수(주)|보통주식", "11,694,082");
        f.put("배당기준일", "2026-12-31");

        DetailResult r = new StockDividendHandler().handle(
                Disclosure.builder().rceptNo("20261221900162").build(), new DetailItem(f, "{}"));

        assertThat(r.grade()).isEqualTo(Grade.INFO);
        assertThat(r.event().getRatio()).isEqualByComparingTo("0.03");
        assertThat(r.event().getNewShares()).isEqualTo(342_278L);
        assertThat(r.event().getPrevShares()).isEqualTo(11_694_082L);
        assertThat(r.schedules().get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    @Test
    void 이사회_승인이면_확정() {
        assertThat(CashDividendHandler.statusOf("이사회")).isEqualTo(EventStatus.CONFIRMED);
        assertThat(CashDividendHandler.statusOf("주주총회")).isEqualTo(EventStatus.PLANNED);
    }
}
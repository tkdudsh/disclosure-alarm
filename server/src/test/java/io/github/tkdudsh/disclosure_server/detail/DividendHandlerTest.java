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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DividendHandlerTest {

    // 2-6g: 상식 검사에 공시일이 필요하다. 코윈로보틱스 실제 공시일
    private static final LocalDate FILED = LocalDate.of(2026, 12, 21);

    private static Disclosure disclosure(String rceptNo) {
        return Disclosure.builder().rceptNo(rceptNo).rceptDate(FILED).build();
    }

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

        DetailResult r = new CashDividendHandler().handle(disclosure("20261221900161"), new DetailItem(f, "{}"));

        assertThat(r.event().getUnitPrice()).isEqualTo(150L);
        assertThat(r.event().getRatio()).isNull();   // 2-6g: 배당률은 읽지 않는다
        assertThat(r.event().getStatus()).isEqualTo(EventStatus.PLANNED);   // Why: 주총 승인 전
        // Why: 지급일이 "-"라 기준일만 남는다
        assertThat(r.schedules()).extracting(s -> s.getKind()).containsExactly(ScheduleKind.RECORD_DATE);
        assertThat(r.schedules().get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    // 2-6g: 필수 칸 두 개만 있어도 통과한다
    @Test
    void 현금배당_필수칸만_있어도_통과() {
        Map<String, String> f = new HashMap<>();
        f.put("1주당 배당금 (원)|보통주식", "300");   // Why: 띄어쓰기가 달라도 같은 칸
        f.put("배당기준일", "2026-12-31");

        DetailResult r = new CashDividendHandler().handle(disclosure("TEST"), new DetailItem(f, "{}"));

        assertThat(r.event().getUnitPrice()).isEqualTo(300L);
        assertThat(r.event().getStatus()).isEqualTo(EventStatus.PLANNED);   // Why: 승인기관이 없으면 확정 아님
    }

    // 2-6g: 지급일 모양이 이상해도 기준일 알림은 막지 않는다
    @Test
    void 지급일을_못_읽어도_기준일은_남는다() {
        Map<String, String> f = new HashMap<>();
        f.put("1주당 배당금(원)|보통주식", "150");
        f.put("배당기준일", "2026-12-31");
        f.put("배당금지급 예정일자", "2027년 4월 중");

        DetailResult r = new CashDividendHandler().handle(disclosure("TEST"), new DetailItem(f, "{}"));

        assertThat(r.schedules()).extracting(s -> s.getKind()).containsExactly(ScheduleKind.RECORD_DATE);
    }

    // 2-6g: 필수 칸이 없거나 말이 안 되면 멈춘다 → FAILED
    @Test
    void 필수칸_문제면_멈춘다() {
        Map<String, String> noRecord = new HashMap<>();
        noRecord.put("1주당 배당금(원)|보통주식", "150");
        assertThatThrownBy(() -> new CashDividendHandler().handle(disclosure("TEST"), new DetailItem(noRecord, "{}")))
                .isInstanceOf(IllegalStateException.class);

        Map<String, String> zero = new HashMap<>();
        zero.put("1주당 배당금(원)|보통주식", "0");
        zero.put("배당기준일", "2026-12-31");
        assertThatThrownBy(() -> new CashDividendHandler().handle(disclosure("TEST"), new DetailItem(zero, "{}")))
                .isInstanceOf(IllegalStateException.class);

        Map<String, String> farDate = new HashMap<>();
        farDate.put("1주당 배당금(원)|보통주식", "150");
        farDate.put("배당기준일", "2029-12-31");   // Why: 공시일 앞뒤 1년 밖
        assertThatThrownBy(() -> new CashDividendHandler().handle(disclosure("TEST"), new DetailItem(farDate, "{}")))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 주식배당_코윈로보틱스() {
        Map<String, String> f = new HashMap<>();
        f.put("1주당 배당주식수 (주)|보통주식", "0.03");
        f.put("배당주식총수 (주)|보통주식", "342,278");
        f.put("발행주식총수(주)|보통주식", "11,694,082");
        f.put("배당기준일", "2026-12-31");

        DetailResult r = new StockDividendHandler().handle(disclosure("20261221900162"), new DetailItem(f, "{}"));

        assertThat(r.grade()).isEqualTo(Grade.INFO);
        assertThat(r.event().getRatio()).isEqualByComparingTo("0.03");
        assertThat(r.event().getNewShares()).isEqualTo(342_278L);
        assertThat(r.event().getPrevShares()).isEqualTo(11_694_082L);
        assertThat(r.schedules().get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    // 2-6g: 주식 수 두 칸이 없어도 통과한다
    @Test
    void 주식배당_필수칸만_있어도_통과() {
        Map<String, String> f = new HashMap<>();
        f.put("1주당 배당주식수(주)|보통주식", "0.05");
        f.put("배당기준일", "2026-12-31");

        DetailResult r = new StockDividendHandler().handle(disclosure("TEST"), new DetailItem(f, "{}"));

        assertThat(r.event().getRatio()).isEqualByComparingTo("0.05");
        assertThat(r.event().getNewShares()).isNull();
    }

    @Test
    void 이사회_승인이면_확정() {
        assertThat(CashDividendHandler.statusOf("이사회")).isEqualTo(EventStatus.CONFIRMED);
        assertThat(CashDividendHandler.statusOf("주주총회")).isEqualTo(EventStatus.PLANNED);
    }
}
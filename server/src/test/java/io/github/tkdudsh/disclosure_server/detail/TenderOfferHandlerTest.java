package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TenderOfferHandlerTest {

    private DetailResult run(String price, String period) {
        Map<String, String> f = new HashMap<>();
        f.put("공개매수대상 주식등|매수 가격", price);
        f.put("공개매수기간", period);
        return new TenderOfferHandler().handle(
                Disclosure.builder().rceptNo("TEST").build(), new DetailItem(f, "{}"));
    }

    @Test
    void 메타바이오메드_자기주식_공개매수() {
        // Why: 20261222000003 원문 그대로. 사는 회사 = 대상 회사
        DetailResult r = run("주당 5,500원", "2026. 12. 22. - 2027. 01. 11. (결제일: 2027. 01. 13.)");

        assertThat(r.grade()).isEqualTo(Grade.DECISION);
        assertThat(r.event().getUnitPrice()).isEqualTo(5_500L);
        assertThat(r.schedules()).extracting(s -> s.getKind())
                .containsExactly(ScheduleKind.TENDER_PERIOD, ScheduleKind.PAYMENT);
        assertThat(r.schedules().get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 22));
        assertThat(r.schedules().get(0).getEndDate()).isEqualTo(LocalDate.of(2027, 1, 11));
        assertThat(r.schedules().get(1).getStartDate()).isEqualTo(LocalDate.of(2027, 1, 13));
    }

    @Test
    void 지투지바이오_다른회사_공개매수() {
        // Why: 20261203000001 원문 그대로. 괄호 앞에 띄어쓰기가 없고, 개시일·종료일 칸이 없다
        DetailResult r = run("주당 4,500원", "2026. 12. 03. - 2026. 12. 22.(결제일: 2026. 12. 24.)");

        assertThat(r.event().getUnitPrice()).isEqualTo(4_500L);
        assertThat(r.schedules().get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 3));
        assertThat(r.schedules().get(0).getEndDate()).isEqualTo(LocalDate.of(2026, 12, 22));
        assertThat(r.schedules().get(1).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 24));
    }

    @Test
    void 결제일이_없으면_응모기간만() {
        DetailResult r = run("주당 4,500원", "2026. 12. 03. - 2026. 12. 22.");
        assertThat(r.schedules()).extracting(s -> s.getKind())
                .containsExactly(ScheduleKind.TENDER_PERIOD);
    }

    @Test
    void 기간_모양이_다르면_멈춘다() {
        // Why: 날짜가 하나뿐이거나 순서가 뒤집히면 추측하지 않는다 → FAILED
        assertThatThrownBy(() -> TenderOfferHandler.dotDates("2026. 12. 03. 부터"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TenderOfferHandler.dotDates("2026. 12. 22. - 2026. 12. 03."))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> TenderOfferHandler.dotDates("2026년 12월 3일 ~ 2026년 12월 22일"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 숫자_꺼내기() {
        assertThat(TenderOfferHandler.firstNumber("1주당 4,500원 (전액 현금 지급)")).isEqualTo(1L);   // Why: "1주당"의 1이 먼저다. 이 모양 칸은 읽지 않는다
        assertThat(TenderOfferHandler.firstNumber("주당 5,500원")).isEqualTo(5_500L);
        assertThatThrownBy(() -> TenderOfferHandler.firstNumber("미정"))
                .isInstanceOf(IllegalStateException.class);
    }
}
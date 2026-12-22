package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;   // 2-6e
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecuritiesFilingHandlerTest {

    // Why: 가짜 저장소. when(...).thenReturn(...)으로 정한 답만 돌려준다
    private final DisclosureRepository repository = mock(DisclosureRepository.class);   // 2-6e
    private final SecuritiesFilingHandler handler = new SecuritiesFilingHandler(repository);

    // Why: 한솔아이원스 실제 응답에서 쓰는 칸만 옮겨 왔다
    private DetailItem hansol() {
        Map<String, String> fields = new HashMap<>();
        fields.put("rcept_no", "20261116001145");
        fields.put("rpt_rcpn", "20261023000102");
        fields.put("asstd", "2026년 12월 14일");
        fields.put("sbd", "2027년 01월 21일 ~ 2027년 01월 22일");
        fields.put("slprc", "9,120");
        return new DetailItem(fields, "{}");
    }

    @Test
    void 원래_사건에_일정과_발행가를_붙인다() {
        CorporateEvent event = CorporateEvent.builder()
                .type(EventType.RIGHTS_OFFERING)
                .groupKey("RIGHTS_OFFERING:20261023000102")
                .build();
        // 2-6e: 이름표가 아니라 결정 공시 번호(rpt_rcpn)로 사건을 찾는다
        when(repository.findEventByRceptNo("20261023000102")).thenReturn(Optional.of(event));

        Disclosure disclosure = Disclosure.builder().rceptNo("20261116001145").grade(Grade.INFO).build();
        DetailResult result = handler.handle(disclosure, hansol());

        assertThat(result.event()).isSameAs(event);          // Why: 새 사건이 아니라 원래 사건이다
        assertThat(event.getUnitPrice()).isEqualTo(9_120L);
        assertThat(result.grade()).isEqualTo(Grade.INFO);
        assertThat(result.schedules()).hasSize(2);

        EventSchedule subscription = result.schedules().stream()
                .filter(s -> s.getKind() == ScheduleKind.SUBSCRIPTION)
                .findFirst().orElseThrow();
        assertThat(subscription.getStartDate()).isEqualTo(LocalDate.of(2027, 1, 21));
        assertThat(subscription.getEndDate()).isEqualTo(LocalDate.of(2027, 1, 22));
        assertThat(subscription.isActionRequired()).isTrue();
    }

    @Test
    void 원래_사건이_없으면_오류() {
        when(repository.findEventByRceptNo(anyString())).thenReturn(Optional.empty());   // 2-6e

        assertThatThrownBy(() -> handler.handle(Disclosure.builder().rceptNo("1").build(), hansol()))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("20261023000102");   // Why: 오류 메시지에 어느 결정 공시인지 나와야 로그로 찾는다
    }
}
package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureDetailResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.ScheduleResponse;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import io.github.tkdudsh.disclosure_server.service.AppQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Why: 주소와 JSON 모양만 확인한다. DB와 DART는 필요 없다
@WebMvcTest(AppApiController.class)
class DisclosureDetailControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean AppQueryService queryService;

    @Test
    void 상세와_일정을_JSON으로_준다() throws Exception {
        when(queryService.disclosureDetail("20261222000001")).thenReturn(Optional.of(new DisclosureDetailResponse(
                "20261222000001", "005930", "삼성전자", LocalDate.of(2026, 12, 22), "현금ㆍ현물배당결정", Grade.INFO,
                "삼성전자 · 현금배당", "1주당 361원", "할 일", null, LocalDate.of(2026, 12, 28), true,
                List.of(new ScheduleResponse(ScheduleKind.RECORD_DATE, LocalDate.of(2026, 12, 31),
                        null, true, false)),
                "https://dart.fss.or.kr/dsaf001/main.do?rcpNo=20261222000001")));

        mvc.perform(get("/api/disclosures/20261222000001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("삼성전자 · 현금배당"))
                .andExpect(jsonPath("$.summary").value("1주당 361원"))
                .andExpect(jsonPath("$.action").value("할 일"))
                .andExpect(jsonPath("$.deadline").value("2026-12-28"))
                .andExpect(jsonPath("$.dartUrl").value("https://dart.fss.or.kr/dsaf001/main.do?rcpNo=20261222000001"))
                .andExpect(jsonPath("$.schedules[0].kind").value("RECORD_DATE"))
                .andExpect(jsonPath("$.schedules[0].startDate").value("2026-12-31"));
    }

    @Test
    void 없는_접수번호는_404() throws Exception {
        when(queryService.disclosureDetail("00000000000000")).thenReturn(Optional.empty());

        mvc.perform(get("/api/disclosures/00000000000000"))
                .andExpect(status().isNotFound());
    }
}

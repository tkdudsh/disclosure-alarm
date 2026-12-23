package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureSummaryResponse;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.service.AppQueryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Why: 주소·파라미터·상태 코드만 확인한다. DB와 DART는 필요 없다
@WebMvcTest(AppApiController.class)
class CompanyDisclosureControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean AppQueryService queryService;

    @Test
    void all이_없으면_false로_조회한다() throws Exception {
        when(queryService.companyDisclosures("005930", false)).thenReturn(Optional.of(List.of(
                new DisclosureSummaryResponse("20261222000001", "005930", "삼성전자",
                        LocalDate.of(2026, 12, 22), "현금ㆍ현물배당결정", Grade.INFO))));

        mvc.perform(get("/api/companies/005930/disclosures"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].rceptNo").value("20261222000001"))
                .andExpect(jsonPath("$[0].rceptDate").value("2026-12-22"))
                .andExpect(jsonPath("$[0].grade").value("INFO"));
    }

    @Test
    void all_true면_노이즈_공시를_grade로_구분할_수_있다() throws Exception {
        when(queryService.companyDisclosures("005930", true)).thenReturn(Optional.of(List.of(
                new DisclosureSummaryResponse("20261222000002", "005930", "삼성전자",
                        LocalDate.of(2026, 12, 22), "기업설명회(IR)개최", Grade.NOISE))));

        mvc.perform(get("/api/companies/005930/disclosures?all=true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].grade").value("NOISE"));

        verify(queryService).companyDisclosures("005930", true);
    }

    @Test
    void 없는_종목코드는_404() throws Exception {
        when(queryService.companyDisclosures("000000", false)).thenReturn(Optional.empty());

        mvc.perform(get("/api/companies/000000/disclosures"))
                .andExpect(status().isNotFound());
    }
}

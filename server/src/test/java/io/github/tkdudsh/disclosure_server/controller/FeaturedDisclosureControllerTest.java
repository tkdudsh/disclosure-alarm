package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.DisclosurePageResponse;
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

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Why: 웹 계층만 띄워서 주소·파라미터·JSON 모양을 확인한다. DB와 DART는 필요 없다
@WebMvcTest(AppApiController.class)
class FeaturedDisclosureControllerTest {

    @Autowired MockMvc mvc;
    @MockitoBean AppQueryService queryService;

    @Test
    void 파라미터가_없으면_첫_페이지_5건() throws Exception {
        when(queryService.featuredDisclosures(0, 5)).thenReturn(new DisclosurePageResponse(
                List.of(new DisclosureSummaryResponse("20261222000001", "005930", "삼성전자",
                        LocalDate.of(2026, 12, 22), "현금ㆍ현물배당결정", Grade.INFO)),
                true));

        mvc.perform(get("/api/disclosures/featured"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].rceptNo").value("20261222000001"))
                .andExpect(jsonPath("$.items[0].stockCode").value("005930"))
                .andExpect(jsonPath("$.items[0].corpName").value("삼성전자"))
                .andExpect(jsonPath("$.items[0].rceptDate").value("2026-12-22"))
                .andExpect(jsonPath("$.items[0].reportName").value("현금ㆍ현물배당결정"))
                .andExpect(jsonPath("$.items[0].grade").value("INFO"))
                .andExpect(jsonPath("$.hasNext").value(true));
    }

    @Test
    void 잘못된_page나_size는_400() throws Exception {
        for (String query : List.of("page=-1", "size=0", "size=51")) {
            mvc.perform(get("/api/disclosures/featured?" + query))
                    .andExpect(status().isBadRequest());
        }
        verifyNoInteractions(queryService);
    }
}

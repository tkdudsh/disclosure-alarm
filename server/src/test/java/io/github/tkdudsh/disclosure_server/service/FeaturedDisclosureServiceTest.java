package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.DisclosurePageResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureSummaryResponse;
import io.github.tkdudsh.disclosure_server.entity.Company;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.explain.EventExplainer;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import io.github.tkdudsh.disclosure_server.repository.EventScheduleRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.SliceImpl;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// Why: DB 없이 "꺼낸 공시를 응답 모양으로 바꾸는 규칙"만 확인한다. Repository는 가짜(mock)를 쓴다
class FeaturedDisclosureServiceTest {

    private final DisclosureRepository disclosureRepository = mock(DisclosureRepository.class);
    private final AppQueryService service = new AppQueryService(mock(CompanyRepository.class),
            disclosureRepository, mock(EventScheduleRepository.class), mock(EventExplainer.class));

    @Test
    void 공시를_응답으로_바꾸고_다음_페이지_여부를_알려준다() {
        Disclosure d = Disclosure.builder()
                .rceptNo("20261222000001")
                .company(new Company("00126380", "005930", "삼성전자", "Y"))
                .reportName("현금ㆍ현물배당결정").reportNameRaw("[기재정정]현금ㆍ현물배당결정")
                .rceptDate(LocalDate.of(2026, 12, 22)).grade(Grade.INFO)
                .build();
        PageRequest request = PageRequest.of(1, 5);
        when(disclosureRepository.findFeatured(Grade.NOISE, request))
                .thenReturn(new SliceImpl<>(List.of(d), request, true));

        DisclosurePageResponse page = service.featuredDisclosures(1, 5);

        assertThat(page.items()).containsExactly(new DisclosureSummaryResponse(
                "20261222000001", "005930", "삼성전자",
                LocalDate.of(2026, 12, 22), "[기재정정]현금ㆍ현물배당결정", Grade.INFO));
        assertThat(page.hasNext()).isTrue();
    }
}

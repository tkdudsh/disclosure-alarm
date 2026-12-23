package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureSummaryResponse;
import io.github.tkdudsh.disclosure_server.entity.Company;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.explain.EventExplainer;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import io.github.tkdudsh.disclosure_server.repository.EventScheduleRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Why: DB 없이 "90일 범위, 없는 종목 구분, 응답 변환" 규칙만 확인한다
class CompanyDisclosureServiceTest {

    private final CompanyRepository companyRepository = mock(CompanyRepository.class);
    private final DisclosureRepository disclosureRepository = mock(DisclosureRepository.class);
    private final AppQueryService service = new AppQueryService(companyRepository,
            disclosureRepository, mock(EventScheduleRepository.class), mock(EventExplainer.class));

    private final Company samsung = new Company("00126380", "005930", "삼성전자", "Y");

    @Test
    void 최근_90일_공시를_응답으로_바꾼다() {
        Disclosure d = Disclosure.builder()
                .rceptNo("20261222000001").company(samsung)
                .reportName("현금ㆍ현물배당결정").reportNameRaw("현금ㆍ현물배당결정")
                .rceptDate(LocalDate.of(2026, 12, 22)).grade(Grade.INFO)
                .build();
        LocalDate since = LocalDate.now(ZoneId.of("Asia/Seoul")).minusDays(90);
        when(companyRepository.findByStockCode("005930")).thenReturn(Optional.of(samsung));
        when(disclosureRepository.findByStock("005930", since, false, Grade.NOISE)).thenReturn(List.of(d));

        assertThat(service.companyDisclosures("005930", false)).contains(List.of(new DisclosureSummaryResponse(
                "20261222000001", "005930", "삼성전자",
                LocalDate.of(2026, 12, 22), "현금ㆍ현물배당결정", Grade.INFO)));
    }

    @Test
    void 없는_종목코드는_빈_값이고_공시를_조회하지_않는다() {
        when(companyRepository.findByStockCode("000000")).thenReturn(Optional.empty());

        assertThat(service.companyDisclosures("000000", false)).isEmpty();
        verifyNoInteractions(disclosureRepository);
    }
}

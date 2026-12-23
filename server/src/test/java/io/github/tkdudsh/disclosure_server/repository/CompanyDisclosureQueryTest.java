package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Company;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Why: 종목·날짜·노이즈 조건과 정렬은 쿼리가 하는 일이라 실제 MySQL로 확인한다
@SpringBootTest
@Transactional   // Why: 넣은 가짜 회사·공시는 테스트가 끝나면 모두 되돌린다
class CompanyDisclosureQueryTest {

    private static final LocalDate SINCE = LocalDate.of(2026, 10, 1);

    @Autowired CompanyRepository companyRepository;
    @Autowired DisclosureRepository disclosureRepository;
    @Autowired EntityManager entityManager;

    private void save(Company company, String rceptNo, LocalDate date, Grade grade) {
        disclosureRepository.save(Disclosure.builder()
                .rceptNo(rceptNo).company(company)
                .reportName("테스트").reportNameRaw("테스트")
                .rceptDate(date).detectedAt(LocalDateTime.now())
                .grade(grade)
                .build());
    }

    @Test
    void 그_종목의_기간_안_공시만_최신순이고_all이면_노이즈도_나온다() {
        Company mine = companyRepository.save(new Company("T0000004", "T00004", "내테스트", "Y"));
        Company other = companyRepository.save(new Company("T0000005", "T00005", "남테스트", "Y"));
        save(mine, "T0000000000201", SINCE, Grade.INFO);                  // Why: 경계 날짜는 포함
        save(mine, "T0000000000202", SINCE.minusDays(1), Grade.INFO);     // Why: 기간 밖은 제외
        save(mine, "T0000000000203", SINCE.plusDays(2), Grade.NOISE);
        save(mine, "T0000000000204", SINCE.plusDays(1), Grade.RISK);
        save(other, "T0000000000205", SINCE.plusDays(3), Grade.RISK);     // Why: 다른 종목은 제외
        entityManager.flush();
        entityManager.clear();

        assertThat(disclosureRepository.findByStock("T00004", SINCE, false, Grade.NOISE))
                .extracting(Disclosure::getRceptNo)
                .containsExactly("T0000000000204", "T0000000000201");
        assertThat(disclosureRepository.findByStock("T00004", SINCE, true, Grade.NOISE))
                .extracting(Disclosure::getRceptNo)
                .containsExactly("T0000000000203", "T0000000000204", "T0000000000201");
    }
}

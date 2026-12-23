package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Company;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Why: 거르기·정렬·페이지는 쿼리가 하는 일이라 실제 MySQL로 확인한다
@SpringBootTest
@Transactional   // Why: 넣은 가짜 회사·공시는 테스트가 끝나면 모두 되돌린다
class FeaturedDisclosureQueryTest {

    @Autowired CompanyRepository companyRepository;
    @Autowired DisclosureRepository disclosureRepository;
    @Autowired EntityManager entityManager;

    // Why: 실제 공시보다 앞에 오도록 먼 미래 날짜를 쓴다
    private void save(Company company, String rceptNo, int day, Grade grade) {
        disclosureRepository.save(Disclosure.builder()
                .rceptNo(rceptNo).company(company)
                .reportName("테스트").reportNameRaw("테스트")
                .rceptDate(LocalDate.of(2099, 1, day)).detectedAt(LocalDateTime.now())
                .grade(grade)
                .build());
    }

    @Test
    void 주요_기업의_노이즈_아닌_공시만_최신순으로_페이지를_나눈다() {
        Company featured = companyRepository.save(new Company("T0000002", "T00002", "주요테스트", "Y"));
        Company other = companyRepository.save(new Company("T0000003", "T00003", "일반테스트", "Y"));
        save(featured, "T0000000000101", 1, Grade.INFO);
        save(featured, "T0000000000102", 3, Grade.RISK);
        save(featured, "T0000000000103", 2, Grade.UNCLASSIFIED);
        save(featured, "T0000000000104", 4, Grade.NOISE);   // Why: 노이즈는 빠져야 한다
        save(other, "T0000000000105", 5, Grade.RISK);       // Why: 주요 기업이 아니면 빠져야 한다
        entityManager.flush();
        // Why: featured는 SQL로만 켜는 값이라 테스트도 SQL로 켠다
        entityManager.createNativeQuery("update company set featured = true where corp_code = 'T0000002'")
                .executeUpdate();
        entityManager.clear();

        Slice<Disclosure> first = disclosureRepository.findFeatured(Grade.NOISE, PageRequest.of(0, 2));
        Slice<Disclosure> second = disclosureRepository.findFeatured(Grade.NOISE, PageRequest.of(1, 2));

        assertThat(first.getContent()).extracting(Disclosure::getRceptNo)
                .containsExactly("T0000000000102", "T0000000000103");
        assertThat(first.hasNext()).isTrue();
        assertThat(second.getContent().get(0).getRceptNo()).isEqualTo("T0000000000101");
    }
}

package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Company;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

// Why: featured 칸이 로컬 MySQL에 실제로 있고 엔티티와 맞는지 확인한다
@SpringBootTest
@Transactional   // Why: 테스트가 끝나면 되돌려서 실제 데이터에 가짜 회사가 남지 않는다
class CompanyFeaturedRepositoryTest {

    @Autowired CompanyRepository companyRepository;
    @Autowired EntityManager entityManager;

    @Test
    void featured는_false로_저장된다() {
        companyRepository.save(new Company("T0000001", "T00001", "테스트회사", "Y"));
        entityManager.flush();   // Why: INSERT를 지금 DB로 보낸다
        entityManager.clear();   // Why: 메모리에 남은 객체가 아니라 DB에서 다시 읽게 한다

        Company saved = companyRepository.findById("T0000001").orElseThrow();

        assertThat(saved.isFeatured()).isFalse();
    }
}

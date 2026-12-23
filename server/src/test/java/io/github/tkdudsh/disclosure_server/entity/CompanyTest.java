package io.github.tkdudsh.disclosure_server.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

// Why: DB 없이도 돌아가는 테스트. 자바 객체의 규칙만 확인한다
class CompanyTest {

    @Test
    void 새_회사는_주요_기업이_아니다() {
        Company company = new Company("99999999", "999999", "테스트회사", "Y");

        assertThat(company.isFeatured()).isFalse();
    }
}

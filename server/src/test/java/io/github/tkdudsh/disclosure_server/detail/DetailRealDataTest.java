package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DetailRealDataTest {

    @Autowired DartClient dartClient;
    @Autowired CompanyRepository companyRepository;

    @Test
    void 무상증자_칸_이름이_실제와_맞다() {
        // Why: HLB이노베이션 2026-12-03 무상증자 결정. 뉴스로 알려진 값과 비교한다
        String corpCode = companyRepository.findByCorpName("HLB이노베이션")
                .orElseThrow(() -> new IllegalStateException("DB의 회사 이름이 다름. company 테이블에서 확인"))
                .getCorpCode();

        List<Map<String, String>> rows = dartClient.fetchDetail("fricDecsn", corpCode, LocalDate.of(2026, 12, 3));
        System.out.println(rows);   // Why: 칸 이름 전체를 눈으로 한 번 본다

        assertThat(rows).isNotEmpty();
        DetailItem item = new DetailItem(rows.get(0), "{}");
        // Why: 칸 이름이 하나라도 틀리면 여기서 "상세 API에 없는 칸" 오류가 난다
        assertThat(item.date("nstk_asstd")).isEqualTo(LocalDate.of(2026, 12, 18));
        assertThat(item.date("nstk_lstprd")).isEqualTo(LocalDate.of(2027, 1, 8));
        assertThat(item.decimal("nstk_ascnt_ps_ostk")).isEqualByComparingTo("0.05");
        assertThat(item.text("rcept_no")).isEqualTo("20261216000340");
        assertThat(item.number("nstk_ostk_cnt")).isEqualTo(1_732_760L);
        assertThat(item.number("bfic_tisstk_ostk")).isEqualTo(34_662_159L);
    }
}
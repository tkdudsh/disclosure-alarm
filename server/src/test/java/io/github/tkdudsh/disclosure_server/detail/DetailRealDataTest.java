package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class DetailRealDataTest {

    @Autowired DartClient dartClient;
    @Autowired CompanyRepository companyRepository;
    @Autowired SecuritiesFilingHandler securitiesFilingHandler;   // 2-6b2

    @Test
    void 무상증자_칸_이름이_실제와_맞다() {
        // Why: HLB이노베이션 2026-12-03 무상증자 결정. 뉴스로 알려진 값과 비교한다
        String corpCode = companyRepository.findByCorpName("HLB이노베이션")
                .orElseThrow(() -> new IllegalStateException("DB의 회사 이름이 다름. company 테이블에서 확인"))
                .getCorpCode();

        // 2-6b: 시작일과 끝날을 같은 날로 넘긴다
        List<Map<String, String>> rows = dartClient.fetchDetail(
                "fricDecsn", corpCode, LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 3));
        System.out.println(rows);   // Why: 칸 이름 전체를 눈으로 한 번 본다

        assertThat(rows).isNotEmpty();
        DetailItem item = new DetailItem(rows.get(0), "{}");
        // Why: 칸 이름이 하나라도 틀리면 여기서 "상세 API에 없는 칸" 오류가 난다
        assertThat(item.date("nstk_asstd")).isEqualTo(LocalDate.of(2026, 12, 18));
        assertThat(item.date("nstk_lstprd")).isEqualTo(LocalDate.of(2027, 1, 8));
        assertThat(item.decimal("nstk_ascnt_ps_ostk")).isEqualByComparingTo("0.05");
        // Why: 주식 수는 12/16 정정 공시에서 바뀌었다. 상세 API는 정정된 최신 보고서만 준다
        assertThat(item.text("rcept_no")).isEqualTo("20261216000340");
        assertThat(item.number("nstk_ostk_cnt")).isEqualTo(1_732_760L);
        assertThat(item.number("bfic_tisstk_ostk")).isEqualTo(34_662_159L);
    }

    // 2-6b
    @Test
    void 감자_칸_이름이_실제와_맞다() {
        String corpCode = companyRepository.findByCorpName("비츠로시스")
                .orElseThrow(() -> new IllegalStateException("DB의 회사 이름이 다름. company 테이블에서 확인"))
                .getCorpCode();

        // Why: 원래 접수일을 모르니 0단계처럼 넓게 조회한다
        List<Map<String, String>> rows = dartClient.fetchDetail(
                "crDecsn", corpCode, LocalDate.of(2026, 6, 1), LocalDate.of(2026, 12, 21));
        System.out.println(rows);

        assertThat(rows).isNotEmpty();
        DetailItem item = new DetailItem(rows.get(0), "{}");
        System.out.println("감자비율 = " + item.decimal("cr_rt_ostk"));   // Why: 값 모양을 눈으로 본다 (실제 66.6)
        assertThat(item.number("bfcr_tisstk_ostk")).isEqualTo(13_390_616L);
        assertThat(item.number("atcr_tisstk_ostk")).isEqualTo(4_463_538L);
        assertThat(item.date("cr_std")).isEqualTo(LocalDate.of(2026, 12, 17));
        assertThat(item.date("crsc_trspprpd_edd")).isEqualTo(LocalDate.of(2027, 1, 11));
        assertThat(item.date("crsc_gmtsck_prd")).isNotNull();
        assertThat(item.date("crsc_nstklstprd")).isNotNull();
    }

    // 2-6b2
    @Test
    void 증권신고서_그룹을_한_줄로_합친다() {
        // Why: API의 날짜 조건은 신고서 접수일(11/16)이 아니라 원래 유상증자 결정일(10/23)이다
        // 2-6e: 6개월 넓히기는 이제 서비스가 한다. 테스트도 서비스와 같은 기간(11/16부터 6개월 전)을 넘긴다
        List<Map<String, String>> rows = securitiesFilingHandler.fetch(
                dartClient, "00625942", LocalDate.of(2026, 5, 16), LocalDate.of(2026, 11, 16));   // 2-6e
        System.out.println(rows);

        assertThat(rows).hasSize(1);
        DetailItem item = new DetailItem(rows.get(0), "{}");
        assertThat(item.text("rpt_rcpn")).isEqualTo("20261023000102");
        assertThat(item.date("asstd")).isEqualTo(LocalDate.of(2026, 12, 14));
        assertThat(item.periodStart("sbd")).isEqualTo(LocalDate.of(2027, 1, 21));
        assertThat(item.periodEnd("sbd")).isEqualTo(LocalDate.of(2027, 1, 22));
        assertThat(item.number("slprc")).isEqualTo(9_120L);   // Why: 증권의종류 그룹에서 합쳐진 칸
    }
}
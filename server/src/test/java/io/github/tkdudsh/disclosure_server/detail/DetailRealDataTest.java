package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.entity.DetailStatus;              // 2-6b
import io.github.tkdudsh.disclosure_server.entity.Disclosure;                // 2-6b
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;  // 2-6b
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;                                                   // 2-6b

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class DetailRealDataTest {


    @Autowired DartClient dartClient;
    @Autowired CompanyRepository companyRepository;
    @Autowired DisclosureRepository disclosureRepository;     // 2-6b
    @Autowired RightsOfferingHandler rightsOfferingHandler;   // 2-6b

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
        System.out.println("감자비율 = " + item.decimal("cr_rt_ostk"));   // Why: 값 모양(66.67? 66.6?)을 눈으로 본다
        assertThat(item.number("bfcr_tisstk_ostk")).isEqualTo(13_390_616L);
        assertThat(item.number("atcr_tisstk_ostk")).isEqualTo(4_463_538L);
        assertThat(item.date("cr_std")).isEqualTo(LocalDate.of(2026, 12, 17));
        assertThat(item.date("crsc_trspprpd_edd")).isEqualTo(LocalDate.of(2027, 1, 11));
        assertThat(item.date("crsc_gmtsck_prd")).isNotNull();
        assertThat(item.date("crsc_nstklstprd")).isNotNull();
    }

    // 2-6b
    @Test
    void 오늘_대기중인_유상증자로_확인() {
        List<Disclosure> pending = disclosureRepository.findTop20ByDetailStatusAndReportNameInOrderByRceptNoAsc(
                DetailStatus.PENDING, rightsOfferingHandler.formKeys());
        assertThat(pending).isNotEmpty();

        int found = 0;
        for (Disclosure d : pending) {
            List<Map<String, String>> rows = dartClient.fetchDetail(
                    "piicDecsn", d.getCompany().getCorpCode(), d.getRceptDate(), d.getRceptDate());
            Optional<Map<String, String>> row = rows.stream()
                    .filter(r -> d.getRceptNo().equals(r.get("rcept_no")))
                    .findFirst();

            // Why: 괄호 없는 서식이 상세 API에 있는지, ic_mthn 값이 어떤 모양인지 눈으로 본다
            System.out.println(d.getReportNameRaw() + " | 찾음=" + row.isPresent()
                    + row.map(r -> " | ic_mthn=" + r.get("ic_mthn")).orElse(""));

            if (row.isPresent()) {
                DetailResult result = rightsOfferingHandler.handle(d, new DetailItem(row.get(), "{}"));
                System.out.println("  → 등급 " + result.grade());
                found++;
            }
        }
        assertThat(found).isPositive();
    }
}
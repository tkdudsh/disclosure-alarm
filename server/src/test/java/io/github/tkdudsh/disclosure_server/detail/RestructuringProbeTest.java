package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Why: 처리기를 만들기 전에 실제 응답의 칸 이름과 값 모양을 눈으로 본다 (2-6b와 같은 방식)
@SpringBootTest
@Transactional   // Why: 공시에서 회사(지연 로딩)를 꺼내려면 트랜잭션 안이어야 한다. 읽기만 한다
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class RestructuringProbeTest {

    @Autowired DartClient dartClient;
    @Autowired DisclosureRepository disclosureRepository;
    // 2-6c: DB에 없는 분할·주식교환 샘플을 회사 이름으로 직접 조회한다
    @Autowired CompanyRepository companyRepository;

    @Test
    void 분할_주식교환_샘플_보기() {
        Map<String, String> samples = Map.of(
                "금양", "cmpDvDecsn",      // 물적분할
                "SK", "stkExtrDecsn",      // 주식교환 (현금교부형 포함)
                "넥써쓰", "stkExtrDecsn");  // 주식교환

        for (Map.Entry<String, String> s : samples.entrySet()) {
            // Why: 회사 이름이 DB와 다르면 건너뛰고 계속한다. 한 회사 때문에 나머지를 못 보면 안 된다
            var company = companyRepository.findByCorpName(s.getKey());
            if (company.isEmpty()) {
                System.out.println("=== DB에 없는 이름: " + s.getKey());
                continue;
            }
            try {
                List<Map<String, String>> rows = dartClient.fetchDetail(
                        s.getValue(), company.get().getCorpCode(),
                        LocalDate.of(2026, 6, 23), LocalDate.of(2026, 12, 22));
                System.out.println("=== " + s.getKey() + " | " + s.getValue() + " | " + rows.size() + "건");
                for (Map<String, String> r : rows) {
                    System.out.println("--- rcept_no = " + r.get("rcept_no"));
                    new TreeMap<>(r).forEach((k, v) -> System.out.println("  " + k + " = " + v));
                }
            } catch (RuntimeException e) {
                System.out.println("=== 실패: " + s.getKey() + " " + e.getMessage());
            }
        }
    }

    // Why: 서식키 → 상세 API 이름
    // 2-6d: 15쌍이라 Map.of(10쌍까지)를 못 쓴다. Map.ofEntries는 개수 제한이 없다
    private static final Map<String, String> API = Map.ofEntries(
            Map.entry("주요사항보고서(회사합병결정)", "cmpMgDecsn"),
            Map.entry("회사합병결정", "cmpMgDecsn"),
            Map.entry("주요사항보고서(회사분할결정)", "cmpDvDecsn"),
            Map.entry("회사분할결정", "cmpDvDecsn"),
            Map.entry("회사분할합병결정", "cmpDvmgDecsn"),
            Map.entry("주요사항보고서(주식교환이전결정)", "stkExtrDecsn"),
            Map.entry("주식교환이전결정", "stkExtrDecsn"),
            // 2-6d: 사채(CB·BW·EB)
            Map.entry("주요사항보고서(전환사채권발행결정)", "cvbdIsDecsn"),
            Map.entry("주요사항보고서(신주인수권부사채권발행결정)", "bdwtIsDecsn"),
            Map.entry("주요사항보고서(교환사채권발행결정)", "exbdIsDecsn"),
            Map.entry("교환사채권발행결정", "exbdIsDecsn"),
            // 2-6d: 영업양수도
            Map.entry("주요사항보고서(영업양수결정)", "bsnInhDecsn"),
            Map.entry("영업양수결정", "bsnInhDecsn"),
            Map.entry("주요사항보고서(영업양도결정)", "bsnTrfDecsn"),
            Map.entry("영업양도결정", "bsnTrfDecsn"));

    @Test
    void 실제_응답_칸_보기() {
        List<Disclosure> samples = disclosureRepository.findAll().stream()
                .filter(d -> API.containsKey(d.getReportName()))
                .toList();
        System.out.println("대상 " + samples.size() + "건");

        for (Disclosure d : samples) {
            String api = API.get(d.getReportName());
            try {   // 2-6d: API 이름이 틀려도 나머지 공시는 계속 본다
                // Why: 2-6e와 같은 규칙. 6개월 전부터 조회하고 접수번호로 내 공시를 찾는다
                List<Map<String, String>> rows = dartClient.fetchDetail(
                        api, d.getCompany().getCorpCode(), d.getRceptDate().minusMonths(6), d.getRceptDate());

                rows.stream()
                        .filter(r -> d.getRceptNo().equals(r.get("rcept_no")))
                        .findFirst()
                        .ifPresentOrElse(
                                r -> {
                                    System.out.println("=== " + d.getCompany().getCorpName() + " | "
                                            + d.getReportNameRaw() + " | " + d.getRceptNo() + " | " + api);
                                    // Why: TreeMap으로 칸 이름을 가나다순(알파벳순) 정렬해서 보기 쉽게 한다
                                    new TreeMap<>(r).forEach((k, v) -> System.out.println("  " + k + " = " + v));
                                },
                                () -> System.out.println("=== 상세 없음: " + d.getRceptNo() + " " + d.getReportNameRaw()));
            } catch (RuntimeException e) {
                System.out.println("=== 실패: " + d.getRceptNo() + " " + api + " " + e.getMessage());
            }
        }
    }
}
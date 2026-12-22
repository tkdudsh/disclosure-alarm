package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Why: 처리기를 만들기 전에 실제 응답의 칸 이름과 값 모양을 눈으로 본다 (2-6b와 같은 방식)
@SpringBootTest
@Transactional   // Why: 공시에서 회사(지연 로딩)를 꺼내려면 트랜잭션 안이어야 한다. 읽기만 한다
class RestructuringProbeTest {

    @Autowired DartClient dartClient;
    @Autowired DisclosureRepository disclosureRepository;

    // Why: 서식키 → 상세 API 이름
    private static final Map<String, String> API = Map.of(
            "주요사항보고서(회사합병결정)", "cmpMgDecsn",
            "회사합병결정", "cmpMgDecsn",
            "주요사항보고서(회사분할결정)", "cmpDvDecsn",
            "회사분할결정", "cmpDvDecsn",
            "회사분할합병결정", "cmpDvmgDecsn",
            "주요사항보고서(주식교환이전결정)", "stkExtrDecsn",
            "주식교환이전결정", "stkExtrDecsn");

    @Test
    void 실제_응답_칸_보기() {
        List<Disclosure> samples = disclosureRepository.findAll().stream()
                .filter(d -> API.containsKey(d.getReportName()))
                .toList();
        System.out.println("대상 " + samples.size() + "건");

        for (Disclosure d : samples) {
            String api = API.get(d.getReportName());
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
        }
    }
}
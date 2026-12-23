package io.github.tkdudsh.disclosure_server.client;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// Why: 원문 XML이 어떤 모양인지(표, 칸 이름) 눈으로 보고 읽는 방법을 정한다
@SpringBootTest
@Transactional   // Why: 공시에서 회사 이름을 꺼내려면 트랜잭션 안이어야 한다. 읽기만 한다
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class DocumentProbeTest {

    @Autowired DartClient dartClient;
    @Autowired DisclosureRepository disclosureRepository;

    private static final Set<String> FORMS = Set.of("현금현물배당결정", "주식배당결정");

    @Test
    void 배당_원문_모양_보기() {
        Map<String, List<Disclosure>> byForm = disclosureRepository.findAll().stream()
                .filter(d -> FORMS.contains(d.getReportName()))
                .collect(Collectors.groupingBy(Disclosure::getReportName));

        byForm.forEach((form, list) -> {
            System.out.println("##### " + form + " " + list.size() + "건");
            // Why: 서식마다 2건만 본다. 원문은 길어서 다 출력하면 로그가 너무 길다
            for (Disclosure d : list.stream().limit(2).toList()) {
                try {
                    Map<String, String> files = dartClient.fetchDocument(d.getRceptNo());
                    System.out.println("=== " + d.getCompany().getCorpName() + " | " + d.getReportNameRaw()
                            + " | " + d.getRceptNo() + " | 파일 " + files.keySet());
                    files.forEach((name, xml) -> {
                        System.out.println("--- " + name + " (" + xml.length() + "자)");
                        System.out.println(xml.substring(0, Math.min(6000, xml.length())));
                    });
                } catch (RuntimeException e) {
                    System.out.println("=== 실패: " + d.getRceptNo() + " " + e.getMessage());
                }
            }
        });
    }
}
package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

// Why: 정정본을 "정정일 하루"로 조회해도 나오는지 확인한다. 안 나오면 조회 기간을 넓혀야 한다
@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class CorrectionProbeTest {

    @Autowired DartClient dartClient;
    @Autowired DisclosureRepository disclosureRepository;

    // Why: 응답이 길어서 접수번호와 이사회 결의일만 뽑아 본다
    private List<String> brief(List<Map<String, String>> rows) {
        return rows.stream().map(r -> r.get("rcept_no") + " / 결의일 " + r.get("bddd")).toList();
    }

    @Test
    void 무상증자_정정본_HLB() {
        // HLB이노베이션: 원본 12/3, 정정본 12/16 (20261216000340)
        System.out.println("12/16 하루: " + brief(dartClient.fetchDetail(
                "fricDecsn", "00155586", LocalDate.of(2026, 12, 16), LocalDate.of(2026, 12, 16))));
        System.out.println("12/3 하루: " + brief(dartClient.fetchDetail(
                "fricDecsn", "00155586", LocalDate.of(2026, 12, 3), LocalDate.of(2026, 12, 3))));
    }

    @Test
    @Transactional   // Why: 회사 정보(지연 로딩)를 꺼내려면 트랜잭션 안이어야 한다. 테스트가 끝나면 되돌린다
    void 유상증자_정정본_오늘() {
        Disclosure d = disclosureRepository.findById("20261221000224").orElseThrow();
        String corpCode = d.getCompany().getCorpCode();
        System.out.println("회사: " + d.getCompany().getCorpName() + " (" + corpCode + ")");

        System.out.println("12/21 하루: " + brief(dartClient.fetchDetail(
                "piicDecsn", corpCode, LocalDate.of(2026, 12, 21), LocalDate.of(2026, 12, 21))));
        System.out.println("6개월: " + brief(dartClient.fetchDetail(
                "piicDecsn", corpCode, LocalDate.of(2026, 6, 21), LocalDate.of(2026, 12, 22))));
    }
}
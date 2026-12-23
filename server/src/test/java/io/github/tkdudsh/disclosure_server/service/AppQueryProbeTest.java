package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.AlertResponse;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

// Why: 실제 DB에 있는 종목으로 알림 목록이 어떻게 나오는지 눈으로 본다. 저장하지 않는다
@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class AppQueryProbeTest {

    @Autowired AppQueryService queryService;
    @Autowired CompanyRepository companyRepository;

    @Test
    void 실제_종목_알림_보기() {
        System.out.println("=== 검색 '코윈' → " + queryService.searchCompanies("코윈"));

        List<String> codes = List.of("코윈로보틱스", "메타바이오메드", "아이텍").stream()
                .map(name -> companyRepository.findByCorpName(name)
                        .orElseThrow(() -> new IllegalStateException("DB에 없는 회사: " + name))
                        .getStockCode())
                .toList();
        System.out.println("=== 종목코드 " + codes);

        for (AlertResponse a : queryService.alerts(codes)) {
            System.out.println("----- " + a.title() + " (" + a.grade() + ", 상세=" + a.detailed() + ")");
            System.out.println("  " + a.summary());
            System.out.println("  할 일: " + a.action() + "   마감: " + a.deadline());
            if (a.caution() != null) {
                System.out.println("  주의: " + a.caution());
            }
            System.out.println("  " + a.dartUrl());
        }
    }
}
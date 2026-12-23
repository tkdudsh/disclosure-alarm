package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Why: 5~7단계 전에 과거 샘플의 원문·상세 API 모양을 본다. 읽기만 한다
@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class OriginalTextProbeTest {

    @Autowired DartClient dartClient;
    @Autowired CompanyRepository companyRepository;
    @Autowired SecuritiesFilingHandler securitiesFilingHandler;
    @Autowired DisclosureRepository disclosureRepository;
    @Autowired CashDividendHandler cashDividendHandler;
    @Autowired StockDividendHandler stockDividendHandler;
    @Autowired TenderOfferHandler tenderOfferHandler;
    // Why: 원문은 수십 쪽이라 통째로 출력하지 않는다. 이 말이 나오는 곳 주변만 본다
    private static final List<String> KEYWORDS = List.of(
            "주식매수청구", "청구기간", "반대의사", "공개매수가격", "매수가격", "공개매수기간", "매수기간");

    @Test
    void 공개매수_두번째_샘플() {
        String rceptNo = "20261203000001";   // 지투지바이오 → 메타바이오메드 공개매수신고서
        Map<String, String> files = dartClient.fetchDocument(rceptNo);
        System.out.println("##### 지투지바이오 공개매수신고서 | 파일 " + files.size() + "개");

        files.values().forEach(xml -> {
            Map<String, String> fields = DocumentTable.parse(xml);
            // Why: TenderOfferHandler가 실제로 읽는 칸 3개
            System.out.println("  [매수 가격] " + fields.get("공개매수대상 주식등|매수 가격"));
            System.out.println("  [개시일]   " + fields.get("공개매수 개시일"));
            System.out.println("  [종료일]   " + fields.get("공개매수 종료일"));
            // 2-6f-5: 날짜가 들어 있을 만한 칸만 본다
            // Why: 두 서류에 공통으로 있는 기간 칸을 찾기 위해서다
            fields.forEach((k, v) -> {
                if (k.contains("기간") || k.contains("개시") || k.contains("결제")) {
                    System.out.println("    " + k + " = " + v.substring(0, Math.min(80, v.length())));
                }
            });
        });
    }
    // 2-6g: DB에 있는 배당·공개매수 공시를 새 규칙으로 다시 읽어 본다. 저장하지 않는다
    @Test
    @Transactional   // Why: 회사 정보를 지연 로딩할 수 있게 열어 두고, 끝나면 되돌린다
    void 새_규칙으로_실제_원문_다시_읽기() {
        Map<String, DetailHandler> handlers = Map.of(
                "현금현물배당결정", cashDividendHandler,
                "주식배당결정", stockDividendHandler,
                "공개매수신고서", tenderOfferHandler);

        for (Disclosure d : disclosureRepository.findAll()) {
            DetailHandler h = handlers.get(d.getReportName());
            if (h == null) {
                continue;
            }
            System.out.print("##### " + d.getRceptNo() + " " + d.getReportName() + " → ");
            try {
                List<Map<String, String>> rows = h.fetchFor(dartClient, d, null, null);
                if (rows.isEmpty()) {
                    System.out.println("원문 없음");
                }
                for (Map<String, String> row : rows) {
                    DetailResult r = h.handle(d, new DetailItem(row, "{}"));
                    System.out.println("가격=" + r.event().getUnitPrice()
                            + " 비율=" + r.event().getRatio()
                            + " 일정=" + r.schedules().stream()
                            .map(s -> s.getKind() + ":" + s.getStartDate() + "~" + s.getEndDate())
                            .toList());
                }
            } catch (RuntimeException e) {
                // Why: 실제 서버라면 FAILED가 될 공시다. 이유를 바로 본다
                System.out.println("FAILED: " + e.getMessage());
            }
        }
    }


    @Test
    void 발행조건확정_가설_확인() {
        String corpCode = companyRepository.findByCorpName("이노스페이스")
                .orElseThrow(() -> new IllegalStateException("DB의 회사 이름이 다름"))
                .getCorpCode();
        // Why: 확정(4/23) 후의 최신 정정본을 보려면 결정일을 포함하도록 6개월 넓게 조회한다
        List<Map<String, String>> rows = securitiesFilingHandler.fetch(
                dartClient, corpCode, LocalDate.of(2025, 10, 23), LocalDate.of(2026, 4, 30));
        System.out.println("=== 이노스페이스 estkRs " + rows.size() + "건");
        for (Map<String, String> r : rows) {
            System.out.println("  rcept_no=" + r.get("rcept_no") + " rpt_rcpn=" + r.get("rpt_rcpn")
                    + " slprc=" + r.get("slprc") + " asstd=" + r.get("asstd") + " sbd=" + r.get("sbd"));
        }
    }

    @Test
    void 원문_표_키_보기() {
        Map<String, String> samples = new LinkedHashMap<>();
        samples.put("20261207000164", "금양 물적분할");
        samples.put("20261221000378", "아티스트컴퍼니 영업양도");
        samples.put("20261222000003", "메타바이오메드 공개매수신고서");

        samples.forEach((rceptNo, label) -> {
            Map<String, String> files = dartClient.fetchDocument(rceptNo);
            System.out.println("##### " + label + " | " + rceptNo);
            files.values().forEach(xml -> DocumentTable.parse(xml).forEach((k, v) -> {
                // Why: 키가 수백 개라 가격·기간·청구 관련만 본다
                if (k.contains("가격") || k.contains("기간") || k.contains("청구") || k.contains("매수")) {
                    System.out.println("  " + k + " = " + v.substring(0, Math.min(120, v.length())));
                }
            }));
        });
    }

    @Test
    void 원문_키워드_주변_보기() {
        Map<String, String> samples = new LinkedHashMap<>();
        samples.put("20261207000164", "금양 물적분할");
        samples.put("20261221000378", "아티스트컴퍼니 영업양도");
        samples.put("20261222000003", "메타바이오메드 공개매수신고서");

        samples.forEach((rceptNo, label) -> {
            Map<String, String> files = dartClient.fetchDocument(rceptNo);
            System.out.println("##### " + label + " | " + rceptNo + " | 파일 " + files.size() + "개");
            files.forEach((name, xml) -> {
                String text = Jsoup.parse(xml).text();   // Why: 태그를 빼고 글자만 본다
                System.out.println("--- " + name + " (" + text.length() + "자)");
                for (String kw : KEYWORDS) {
                    int from = 0;
                    for (int n = 0; n < 2; n++) {   // Why: 키워드마다 처음 2곳만
                        int i = text.indexOf(kw, from);
                        if (i < 0) {
                            break;
                        }
                        System.out.println("  [" + kw + "] " + text.substring(Math.max(0, i - 80),
                                Math.min(text.length(), i + 220)));
                        from = i + kw.length();
                    }
                }
            });
        });
    }
}
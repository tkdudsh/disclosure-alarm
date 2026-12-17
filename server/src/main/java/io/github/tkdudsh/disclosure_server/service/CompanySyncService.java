package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.client.CorpCodeParser;
import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.client.dto.CorpCodeRow;
import io.github.tkdudsh.disclosure_server.client.dto.DartCompanyResponse;
import io.github.tkdudsh.disclosure_server.entity.Company;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j                      // Why: log.info(...)를 쓸 수 있게 Lombok이 로거를 만들어 준다
@Service
@RequiredArgsConstructor    // Why: final 필드를 받는 생성자를 Lombok이 만들고, Spring이 그 생성자로 주입한다
public class CompanySyncService {

    private static final Set<String> MARKETS = Set.of("Y", "K");   // Why: 코스피·코스닥만 서비스 대상
    private static final long PAUSE_MS = 100;                       // Why: DART를 너무 빠르게 부르지 않도록 쉬는 시간

    private final DartClient dartClient;
    private final CompanyRepository companyRepository;

    public void sync() {
        List<CorpCodeRow> listed = CorpCodeParser.parse(dartClient.fetchCorpCodeZip()).stream()
                .filter(CorpCodeRow::isListed)
                .toList();

        // Why: 회사마다 DB를 조회하지 않고, 한 번에 읽어 Map에서 찾는다 (수천 번 → 1번)
        Map<String, Company> saved = companyRepository.findAll().stream()
                .collect(Collectors.toMap(Company::getCorpCode, Function.identity()));

        int added = 0;
        int updated = 0;
        int skipped = 0;

        for (CorpCodeRow row : listed) {
            Company existing = saved.get(row.corpCode());

            if (existing != null) {
                if (existing.updateInfo(row.stockCode(), row.corpName())) {
                    companyRepository.save(existing);
                    updated++;
                }
                continue;   // Why: 이미 있는 회사는 company.json을 다시 부르지 않는다
            }

            DartCompanyResponse info = dartClient.fetchCompany(row.corpCode());
            pause();

            if (!MARKETS.contains(info.corpCls())) {
                skipped++;  // Why: 코넥스(N), 기타(E, 상장폐지 등)는 저장하지 않는다
                continue;
            }
            companyRepository.save(new Company(row.corpCode(), row.stockCode(), row.corpName(), info.corpCls()));
            added++;
        }

        log.info("회사 동기화 끝: 상장 {}개 중 추가 {}, 수정 {}, 제외 {}", listed.size(), added, updated, skipped);
    }

    private void pause() {
        try {
            Thread.sleep(PAUSE_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();   // Why: 서버 종료 신호를 지우지 않고 다시 표시해 둔다
            throw new IllegalStateException("회사 동기화가 중단됨", e);
        }
    }
}
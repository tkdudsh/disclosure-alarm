package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.classifier.Classification;
import io.github.tkdudsh.disclosure_server.classifier.DisclosureClassifier;
import io.github.tkdudsh.disclosure_server.classifier.JudgeBy;              // 2-6a
import io.github.tkdudsh.disclosure_server.classifier.ParsedTitle;          // 2-6b
import io.github.tkdudsh.disclosure_server.classifier.TitleParser;
import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.client.DartValueParser;
import io.github.tkdudsh.disclosure_server.client.dto.DartListItem;
import io.github.tkdudsh.disclosure_server.client.dto.DartListResponse;
import io.github.tkdudsh.disclosure_server.entity.Company;
import io.github.tkdudsh.disclosure_server.entity.DetailStatus;            // 2-6a
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DisclosureCollectService {

    // Why: 배포 서버는 보통 UTC다. 한국 날짜로 조회하지 않으면 오전 9시 전까지 하루 늦게 조회한다
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final Set<String> MARKETS = Set.of("Y", "K");
    private static final int MAX_PAGES = 30;   // Why: 안전장치. 한 번에 3,000건까지만 읽는다

    private final DartClient dartClient;
    private final DisclosureClassifier classifier;
    private final CompanyRepository companyRepository;
    private final DisclosureRepository disclosureRepository;

    // Why: 한 페이지를 처리한 결과. 저장한 수와 "전부 아는 공시였는지"
    private record PageResult(int saved, boolean allKnown) { }

    /** 새 공시를 모아 저장하고, 등급별 저장 건수를 돌려준다 */
    public Map<Grade, Integer> collect() {
        LocalDate today = LocalDate.now(SEOUL);
        LocalDateTime now = LocalDateTime.now(SEOUL);
        Map<Grade, Integer> counts = new EnumMap<>(Grade.class);

        for (int page = 1; page <= MAX_PAGES; page++) {
            DartListResponse response = dartClient.fetchList(today.minusDays(1), today, page);

            List<DartListItem> listed = response.list().stream()
                    .filter(item -> MARKETS.contains(item.corpCls()))
                    .toList();

            PageResult result = savePage(listed, now, counts);

            int totalPage = response.totalPage() == null ? 0 : response.totalPage();
            // Why: 최신순이라, 이 페이지의 상장사 공시가 전부 아는 공시면 그 뒤도 전부 아는 공시다
            if (result.allKnown() || page >= totalPage) {
                break;
            }
        }

        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        if (total > 0) {
            log.info("공시 수집: 새 공시 {}건 {}", total, counts);
        }
        return counts;
    }

    private PageResult savePage(List<DartListItem> listed, LocalDateTime now, Map<Grade, Integer> counts) {
        if (listed.isEmpty()) {
            return new PageResult(0, false);   // Why: 상장사 공시가 없는 페이지는 판단할 수 없으니 다음 페이지로 간다
        }

        // Why: 공시마다 DB를 묻지 않고, 페이지의 접수번호 100개를 쿼리 한 번으로 확인한다
        Set<String> known = disclosureRepository.findAllById(
                        listed.stream().map(DartListItem::rceptNo).toList())
                .stream()
                .map(Disclosure::getRceptNo)
                .collect(Collectors.toSet());

        Map<String, Company> companies = companyRepository.findAllById(
                        listed.stream().map(DartListItem::corpCode).distinct().toList())
                .stream()
                .collect(Collectors.toMap(Company::getCorpCode, Function.identity()));

        List<Disclosure> toSave = new ArrayList<>();
        for (DartListItem item : listed) {
            if (known.contains(item.rceptNo())) {
                continue;
            }
            Company company = companies.get(item.corpCode());
            if (company == null) {
                // Why: 새로 상장한 회사일 수 있다. 매주 회사 목록 동기화 때 들어온다
                log.info("회사 목록에 없는 상장사, 건너뜀: {} ({})", item.corpName(), item.corpCode());
                continue;
            }

            Classification c = classifier.classify(item.reportNm());
            // 2-6b: 제목을 한 번만 분석해서 사유(memo)와 자회사 여부(subsidiary) 두 곳에 쓴다
            ParsedTitle title = TitleParser.parse(item.reportNm());
            if (c.grade() == Grade.UNCLASSIFIED) {
                log.warn("미분류 서식: {} | {}", c.formKey(), item.reportNm().trim());
            }

            toSave.add(Disclosure.builder()
                    .rceptNo(item.rceptNo())
                    .company(company)
                    .reportName(cut(c.formKey(), 300))
                    .reportNameRaw(cut(item.reportNm().trim(), 300))
                    .reason(cut(title.memo(), 300))                                         // 2-6b
                    .filerName(cut(item.flrNm(), 100))
                    .rceptDate(DartValueParser.parseDate(item.rceptDt()))
                    .detectedAt(now)
                    .grade(c.grade())
                    .isCorrection(c.amended())
                    .rm(cut(item.rm(), 20))
                    .detailStatus(needsDetail(c, title) ? DetailStatus.PENDING : null)      // 2-6b
                    .build());
            counts.merge(c.grade(), 1, Integer::sum);
        }

        disclosureRepository.saveAll(toSave);
        return new PageResult(toSave.size(), known.size() == listed.size());
    }

    // 2-6b
    // Why: 상세 API를 봐야 하는 공시만 대기열에 넣는다
    //      DETAIL(등급 확정 필요) 또는 사건 종류가 있는 공시(일정 저장 필요)
    // 2-6e: 정정 공시도 넣는다. 저장할 때(DetailWriter) 원래 사건을 찾아 고친다
    // Why: 자회사·종속회사 공시는 다른 회사의 사건이다. 내 주식의 일정이 아니다
    private static boolean needsDetail(Classification c, ParsedTitle title) {
        if (title.subsidiary()) {                                                           // 2-6e
            return false;
        }
        return c.judgeBy() == JudgeBy.DETAIL || c.eventType() != null;
    }

    // Why: DB 칸 길이를 넘는 값이 오면 저장이 통째로 실패한다. 넘는 부분만 자른다
    private static String cut(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
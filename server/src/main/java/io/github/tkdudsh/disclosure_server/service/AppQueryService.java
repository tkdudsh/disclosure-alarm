package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.AlertResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.CompanyResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureDetailResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DisclosurePageResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureSummaryResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.ScheduleResponse;
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.explain.EventExplainer;
import io.github.tkdudsh.disclosure_server.explain.Explanation;
import io.github.tkdudsh.disclosure_server.repository.CompanyRepository;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import io.github.tkdudsh.disclosure_server.repository.EventScheduleRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Slice;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// 2-9: 앱이 읽어 가는 조회를 모은다. 저장은 하지 않는다
@Slf4j
@Service
@Transactional(readOnly = true)   // Why: 읽기만 한다. 회사·사건을 지연 로딩할 수 있게 트랜잭션은 열어 둔다
public class AppQueryService {

    static final int LOOKBACK_DAYS = 90;
    public static final int MAX_STOCKS = 50;
    public static final int MAX_PAGE_SIZE = 50;
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    // Why: 마감일 빠른 순. 마감일이 없으면 뒤로, 그 안에서는 최근 공시 먼저
    private static final Comparator<AlertResponse> ORDER = Comparator
            .comparing(AlertResponse::deadline, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(AlertResponse::rceptDate, Comparator.reverseOrder());

    private final CompanyRepository companyRepository;
    private final DisclosureRepository disclosureRepository;
    private final EventScheduleRepository scheduleRepository;
    private final EventExplainer explainer;

    public AppQueryService(CompanyRepository companyRepository, DisclosureRepository disclosureRepository,
                           EventScheduleRepository scheduleRepository, EventExplainer explainer) {
        this.companyRepository = companyRepository;
        this.disclosureRepository = disclosureRepository;
        this.scheduleRepository = scheduleRepository;
        this.explainer = explainer;
    }

    public List<CompanyResponse> searchCompanies(String query) {
        String q = query == null ? "" : query.trim();
        // Why: 빈 검색어로 전체 회사를 돌려주지 않는다
        if (q.isEmpty()) {
            return List.of();
        }
        return companyRepository.findTop20ByCorpNameContainingOrStockCodeStartingWithOrderByCorpNameAsc(q, q)
                .stream().map(CompanyResponse::of).toList();
    }

    public DisclosurePageResponse featuredDisclosures(int page, int size) {
        Slice<Disclosure> slice = disclosureRepository.findFeatured(Grade.NOISE, PageRequest.of(page, size));
        return new DisclosurePageResponse(
                slice.stream().map(DisclosureSummaryResponse::of).toList(), slice.hasNext());
    }

    // Why: "없는 종목"(빈 Optional)과 "공시가 없는 종목"(빈 목록)은 앱에서 다르게 보여야 한다
    public Optional<List<DisclosureSummaryResponse>> companyDisclosures(String stockCode, boolean all) {
        if (companyRepository.findByStockCode(stockCode).isEmpty()) {
            return Optional.empty();
        }
        // Why: 알림 목록과 같은 90일 기준을 써서 두 화면의 범위가 어긋나지 않게 한다
        LocalDate since = LocalDate.now(SEOUL).minusDays(LOOKBACK_DAYS);
        return Optional.of(disclosureRepository.findByStock(stockCode, since, all, Grade.NOISE)
                .stream().map(DisclosureSummaryResponse::of).toList());
    }

    public Optional<DisclosureDetailResponse> disclosureDetail(String rceptNo) {
        return disclosureRepository.findById(rceptNo).map(this::detailOf);
    }

    private DisclosureDetailResponse detailOf(Disclosure d) {
        CorporateEvent e = d.getEvent();
        if (e == null) {
            Explanation x = explainer.fallback(d.getCompany().getCorpName(), d.getReportName());
            return DisclosureDetailResponse.of(d, x, false, List.of());
        }
        List<EventSchedule> schedules = scheduleRepository.findByEventIn(List.of(e));
        Explained explained = explainSafely(d, e, schedules);
        // Why: 앱에서 위에서부터 시간 순서로 보여 줄 수 있게 정렬해서 보낸다
        List<ScheduleResponse> timeline = schedules.stream()
                .sorted(Comparator.comparing(EventSchedule::getStartDate).thenComparing(EventSchedule::getKind))
                .map(ScheduleResponse::of)
                .toList();
        return DisclosureDetailResponse.of(d, explained.explanation(), explained.detailed(), timeline);
    }

    public List<AlertResponse> alerts(Collection<String> stockCodes) {
        if (stockCodes.isEmpty()) {
            return List.of();
        }
        LocalDate since = LocalDate.now(SEOUL).minusDays(LOOKBACK_DAYS);
        List<Disclosure> disclosures = disclosureRepository.findAlertTargets(stockCodes, since, Grade.NOISE);

        // Why: 한 사건에 공시가 여러 개(원본·정정·증권신고서) 붙는다. 사건마다 가장 최근 공시 하나만 남긴다
        Map<Long, Disclosure> latestByEvent = new HashMap<>();
        List<Disclosure> titleOnly = new ArrayList<>();
        for (Disclosure d : disclosures) {
            if (d.getEvent() == null) {
                titleOnly.add(d);   // Why: FAILED·NO_DATA·대기 중·제목 분류만 있는 공시. 제목으로라도 알린다
                continue;
            }
            latestByEvent.merge(d.getEvent().getId(), d,
                    (a, b) -> a.getRceptNo().compareTo(b.getRceptNo()) >= 0 ? a : b);
        }

        Map<Long, List<EventSchedule>> schedulesByEvent = schedulesOf(latestByEvent.values());

        List<AlertResponse> result = new ArrayList<>();
        for (Disclosure d : latestByEvent.values()) {
            CorporateEvent e = d.getEvent();
            Explained x = explainSafely(d, e, schedulesByEvent.getOrDefault(e.getId(), List.of()));
            result.add(AlertResponse.of(d, e.getGrade(), x.explanation(), x.detailed()));
        }
        for (Disclosure d : titleOnly) {
            Explanation x = explainer.fallback(d.getCompany().getCorpName(), d.getReportName());
            result.add(AlertResponse.of(d, d.getGrade(), x, false));
        }
        result.sort(ORDER);
        return result;
    }

    // Why: 일정은 사건마다 따로 조회하지 않고 한 번에 가져와 사건별로 나눈다
    private Map<Long, List<EventSchedule>> schedulesOf(Collection<Disclosure> disclosures) {
        Map<Long, List<EventSchedule>> byEvent = new HashMap<>();
        if (disclosures.isEmpty()) {
            return byEvent;
        }
        List<CorporateEvent> events = disclosures.stream().map(Disclosure::getEvent).toList();
        for (EventSchedule s : scheduleRepository.findByEventIn(events)) {
            byEvent.computeIfAbsent(s.getEvent().getId(), k -> new ArrayList<>()).add(s);
        }
        return byEvent;
    }

    // Why: 알림 목록과 상세 화면이 같은 실패 처리를 쓰도록 문장과 성공 여부만 돌려준다
    private record Explained(Explanation explanation, boolean detailed) {
    }

    // Why: 사건 하나의 문장 만들기가 실패해도 목록 전체가 깨지면 안 된다. 그 사건만 제목 문장으로 바꾼다
    private Explained explainSafely(Disclosure d, CorporateEvent e, List<EventSchedule> schedules) {
        try {
            return new Explained(explainer.explain(d.getCompany().getCorpName(), e, schedules), true);
        } catch (RuntimeException ex) {
            log.warn("문장 만들기 실패, 제목으로 대신함: {} ({})", d.getRceptNo(), ex.getMessage());
            return new Explained(explainer.fallback(d.getCompany().getCorpName(), d.getReportName()), false);
        }
    }
}

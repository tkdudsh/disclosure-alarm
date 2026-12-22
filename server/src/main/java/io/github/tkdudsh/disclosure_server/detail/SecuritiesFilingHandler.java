package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import io.github.tkdudsh.disclosure_server.repository.CorporateEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
@RequiredArgsConstructor
public class SecuritiesFilingHandler implements DetailHandler {

    private static final String GENERAL = "일반사항";
    private static final String STOCK_TYPE = "증권의종류";

    private final CorporateEventRepository eventRepository;

    @Override
    public Set<String> formKeys() {
        return Set.of("증권신고서(지분증권)");
    }

    @Override
    public String apiName() {
        return "estkRs";       // 증권신고서(지분증권)
    }

    // Why: 응답이 그룹으로 나뉜다. 일반사항 줄에 같은 신고서의 보통주 줄을 합쳐서
    //      다른 상세 API와 같은 "줄 목록"으로 만든다. 그러면 서비스와 DetailItem을 그대로 쓴다
    @Override
    public List<Map<String, String>> fetch(DartClient dartClient, String corpCode, LocalDate from, LocalDate to) {
        // Why: 이 API의 날짜 조건은 신고서 접수일이 아니라 "원래 유상증자 결정 공시의 접수일"이다 (2026-12-22 확인)
        //      결정은 신고서보다 먼저 나오므로 6개월 전까지 넓게 조회하고, 접수번호로 내 신고서를 찾는다
        //      결정이 6개월보다 오래됐으면 NO_DATA가 된다 (추측하지 않는다)
        Map<String, List<Map<String, String>>> groups =
                dartClient.fetchGroups(apiName(), corpCode, from.minusMonths(6), to);
        List<Map<String, String>> general = groups.getOrDefault(GENERAL, List.of());
        List<Map<String, String>> stockTypes = groups.getOrDefault(STOCK_TYPE, List.of());

        List<Map<String, String>> rows = new ArrayList<>();
        for (Map<String, String> generalRow : general) {
            Map<String, String> merged = new HashMap<>(generalRow);
            // Why: 우선주 등 다른 종류는 이 앱에서 다루지 않는다. 보통주 줄이 없으면 slprc 칸이 없어서 FAILED가 된다
            stockTypes.stream()
                    .filter(s -> Objects.equals(generalRow.get("rcept_no"), s.get("rcept_no")))
                    .filter(s -> "보통주".equals(s.get("stksen")))
                    .findFirst()
                    .ifPresent(merged::putAll);
            rows.add(merged);
        }
        return rows;
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        String originalRceptNo = item.text("rpt_rcpn");
        if (originalRceptNo == null) {
            throw new IllegalStateException("원래 결정 공시 접수번호(rpt_rcpn)가 비어 있음");
        }

        // Why: 증권신고서는 새 사건이 아니다. 2-6b에서 만든 유상증자 사건에 일정과 발행가를 붙인다
        // Why: 원래 사건이 없으면 추측해서 만들지 않는다. FAILED로 두고 로그를 본다
        String groupKey = "RIGHTS_OFFERING:" + originalRceptNo;
        CorporateEvent event = eventRepository.findByGroupKey(groupKey)
                .orElseThrow(() -> new IllegalStateException("원래 유상증자 사건이 없음: " + groupKey));

        // Why: 최초 신고서의 예정 발행가다. 확정가는 [발행조건확정] 정정에서 바뀐다(2-6e)
        event.updateOfferingPrice(item.number("slprc"));

        List<EventSchedule> schedules = new ArrayList<>();
        // Why: 이날 주주여야 청약 권리가 생긴다. 매수 마감일(2영업일 전)은 2-7에서 계산한다
        addSchedule(schedules, event, ScheduleKind.RECORD_DATE, item.date("asstd"), null, true);
        // Why: 이 기간에 청약하지 않으면 권리가 사라진다. 이 앱의 핵심 알림
        addSchedule(schedules, event, ScheduleKind.SUBSCRIPTION,
                item.periodStart("sbd"), item.periodEnd("sbd"), true);

        // Why: 증권신고서 공시의 등급은 그대로 둔다. 유상증자 등급은 결정 공시(2-6b)에서 이미 정했다
        return new DetailResult(disclosure.getGrade(), event, schedules);
    }
}
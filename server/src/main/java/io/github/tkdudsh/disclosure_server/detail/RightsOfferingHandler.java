package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;
import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;

@Component
public class RightsOfferingHandler implements DetailHandler {

    @Override
    public Set<String> formKeys() {
        // Why: 괄호 없는 쪽은 상세 API에 없을 수 있다. 없으면 NO_DATA가 되어 안전하다
        return Set.of("주요사항보고서(유상증자결정)", "유상증자결정");
    }

    @Override
    public String apiName() {
        return "piicDecsn";     // 유상증자 결정
    }

    @Override
    public DetailResult handle(Disclosure disclosure, DetailItem item) {
        Grade grade = gradeOf(item.text("ic_mthn"));

        CorporateEvent event = CorporateEvent.builder()
                .company(disclosure.getCompany())
                .type(EventType.RIGHTS_OFFERING)
                .grade(grade)
                .status(EventStatus.PLANNED)    // Why: 발행가가 아직 예정이다. 확정은 증권신고서(2-6b2)
                .groupKey("RIGHTS_OFFERING:" + disclosure.getRceptNo())
                .newShares(item.number("nstk_ostk_cnt"))       // 새로 발행하는 보통주 수
                .prevShares(item.number("bfic_tisstk_ostk"))   // 증자 전 보통주 총수
                .rawJson(item.rawJson())
                .build();

        // Why: 청약일·기준일은 이 API에 없다. 일정은 2-6b2에서 증권신고서로 채운다
        return new DetailResult(grade, event, List.of());
    }

    // Why: static으로 두면 테스트에서 처리기 없이 규칙만 바로 검사할 수 있다
    static Grade gradeOf(String method) {
        if (method == null) {
            throw new IllegalStateException("증자 방식(ic_mthn)이 비어 있음");
        }
        if (method.contains("주주배정") || method.contains("주주우선")) {
            return Grade.DECISION;
        }
        if (method.contains("제3자배정") || method.contains("일반공모")) {
            return Grade.INFO;
        }
        throw new IllegalStateException("처음 보는 증자 방식: " + method);
    }
}
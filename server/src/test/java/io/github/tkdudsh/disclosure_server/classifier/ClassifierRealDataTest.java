package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.client.dto.DartListItem;
import io.github.tkdudsh.disclosure_server.client.dto.DartListResponse;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Why: 통과/실패를 보는 테스트가 아니라, 실제 제목이 어떻게 분류되는지 눈으로 보는 도구다
@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class ClassifierRealDataTest {

    @Autowired
    DartClient dartClient;

    @Autowired
    DisclosureClassifier classifier;

    @Test
    void 최근_공시_300건을_분류해_본다() {
        LocalDate today = LocalDate.now();
        List<DartListItem> items = new ArrayList<>();
        for (int page = 1; page <= 3; page++) {   // Why: 100건씩 3페이지 = 최근 300건
            DartListResponse response = dartClient.fetchList(today.minusDays(7), today, page);
            items.addAll(response.list());
        }

        Map<Grade, Integer> counts = new TreeMap<>();     // Why: TreeMap은 키 순서(enum 순서)로 정렬해 출력한다
        Map<String, Integer> unclassified = new TreeMap<>();

        for (DartListItem item : items) {
            Classification result = classifier.classify(item.reportNm());
            counts.merge(result.grade(), 1, Integer::sum);

            if (result.grade() == Grade.UNCLASSIFIED) {
                unclassified.merge(result.formKey(), 1, Integer::sum);   // Why: 원래 제목 대신 서식 키로 모은다
            }
            if (result.grade() == Grade.RISK) {
                System.out.println("위험 | " + item.corpName() + " | " + item.reportNm().trim()
                        + " | https://dart.fss.or.kr/dsaf001/main.do?rcpNo=" + item.rceptNo());
            }
        }

        System.out.println("===== 등급별 개수 (전체 " + items.size() + "건) =====");
        counts.forEach((grade, n) -> System.out.println(grade + ": " + n));
        System.out.println("===== 미분류 제목 =====");
        unclassified.forEach((title, n) -> System.out.println(n + "건 | " + title));
    }
}
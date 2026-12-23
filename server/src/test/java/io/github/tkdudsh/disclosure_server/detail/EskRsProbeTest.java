package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

// Why: 증권신고서 API의 날짜 조건이 무엇을 기준으로 하는지 찾는다
@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class EstkRsProbeTest {

    @Autowired DartClient dartClient;

    @Test
    void 어느_날짜로_조회되는지_찾는다() {
        for (int month = 1; month <= 12; month++) {
            LocalDate from = LocalDate.of(2026, month, 1);
            LocalDate to = from.withDayOfMonth(from.lengthOfMonth());
            var groups = dartClient.fetchGroups("estkRs", "00625942", from, to);
            System.out.println(month + "월: " + (groups.isEmpty() ? "없음" : groups.get("일반사항")));
        }
        // Why: 원래 유상증자 결정일(10/23)과 신고서 접수일(11/16) 하루씩도 확인한다
        System.out.println("10/23 하루: " + dartClient.fetchGroups(
                "estkRs", "00625942", LocalDate.of(2026, 10, 23), LocalDate.of(2026, 10, 23)));
        System.out.println("11/16 하루: " + dartClient.fetchGroups(
                "estkRs", "00625942", LocalDate.of(2026, 11, 16), LocalDate.of(2026, 11, 16)));
    }
}
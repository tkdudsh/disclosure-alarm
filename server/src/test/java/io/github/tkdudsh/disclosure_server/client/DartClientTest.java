package io.github.tkdudsh.disclosure_server.client;

import io.github.tkdudsh.disclosure_server.client.dto.DartListResponse;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

// Why: 실제 DART에 요청해서 키·주소·JSON 변환이 모두 맞는지 한 번에 확인한다
@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class DartClientTest {

    @Autowired
    DartClient dartClient;

    @Test
    void 어제와_오늘_공시_목록을_가져온다() {
        LocalDate today = LocalDate.now();
        DartListResponse response = dartClient.fetchList(today.minusDays(1), today, 1);

        // Why: 주말·휴일에는 0건(013)일 수 있어서 두 상태 모두 정상으로 본다
        assertThat(response.status()).isIn("000", "013");

        // Why: 눈으로도 확인하려고 개수와 첫 공시 제목을 출력한다
        System.out.println("전체 " + response.totalCount() + "건");
        if (!response.list().isEmpty()) {
            System.out.println("가장 최근 공시: " + response.list().get(0).corpName()
                    + " / " + response.list().get(0).reportNm());
        }
    }
}
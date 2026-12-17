package io.github.tkdudsh.disclosure_server;

import io.github.tkdudsh.disclosure_server.repository.MarketHolidayRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

// Why: 실제 서버처럼 전체를 띄워서, 엔티티가 로컬 MySQL의 테이블을 읽는지 확인한다
@SpringBootTest
class MarketHolidayRepositoryTest {

    @Autowired
    MarketHolidayRepository marketHolidayRepository;

    @Test
    void 휴장일_18개가_들어있다() {
        // Why: holidays.sql로 넣은 개수와 같으면 엔티티·Repository·DB 연결이 모두 맞다는 뜻이다
        assertThat(marketHolidayRepository.count()).isEqualTo(18);
    }
}
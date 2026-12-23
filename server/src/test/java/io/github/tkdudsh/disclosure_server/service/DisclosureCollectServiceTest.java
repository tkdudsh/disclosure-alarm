package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.entity.Grade;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

// Why: 실제 DART와 실제 DB를 쓴다. 저장된 공시는 어차피 서비스에 필요한 실제 데이터라 지우지 않는다
@SpringBootTest
@Disabled("실제 DART 호출 - 필요할 때 직접 켜서 실행")
class DisclosureCollectServiceTest {

    @Autowired
    DisclosureCollectService collectService;

    @Autowired
    DisclosureRepository disclosureRepository;

    @Test
    void 두_번_수집해도_같은_공시는_한_번만_저장된다() {
        Map<Grade, Integer> first = collectService.collect();
        long afterFirst = disclosureRepository.count();

        Map<Grade, Integer> second = collectService.collect();
        long afterSecond = disclosureRepository.count();

        // Why: 두 번째에는 그 사이 새로 올라온 공시만 들어온다. 늘어난 수 = 두 번째에 저장한 수
        int secondSaved = second.values().stream().mapToInt(Integer::intValue).sum();
        assertThat(afterSecond - afterFirst).isEqualTo(secondSaved);

        System.out.println("첫 수집: " + first + " / 두 번째: " + second + " / DB 총 " + afterSecond + "건");
    }
}
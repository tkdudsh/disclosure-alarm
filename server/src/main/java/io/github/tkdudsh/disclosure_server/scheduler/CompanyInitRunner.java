package io.github.tkdudsh.disclosure_server.scheduler;

import io.github.tkdudsh.disclosure_server.service.CompanySyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
// Why: 설정값이 true일 때만 이 클래스를 만든다. 테스트나 평소 실행에서는 아예 존재하지 않는다
@ConditionalOnProperty(name = "app.company-sync-on-start", havingValue = "true")
public class CompanyInitRunner implements ApplicationRunner {

    private final CompanySyncService companySyncService;

    @Override
    public void run(ApplicationArguments args) {   // Why: 서버가 다 켜진 직후에 한 번 실행된다
        log.info("회사 목록 동기화 시작");
        companySyncService.sync();
    }
}
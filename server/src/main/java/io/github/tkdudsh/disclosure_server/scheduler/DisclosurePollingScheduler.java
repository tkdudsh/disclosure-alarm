package io.github.tkdudsh.disclosure_server.scheduler;

import io.github.tkdudsh.disclosure_server.client.DartApiException;
import io.github.tkdudsh.disclosure_server.service.CompanySyncService;
import io.github.tkdudsh.disclosure_server.service.DisclosureCollectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
// Why: 설정값이 true일 때만 만든다. 테스트에서는 아예 존재하지 않는다
@ConditionalOnProperty(name = "app.polling-enabled", havingValue = "true")
public class DisclosurePollingScheduler {

    private final DisclosureCollectService collectService;
    private final CompanySyncService companySyncService;

    // Why: 이전 실행이 끝난 뒤 5분 쉬고 다시 돈다. 서버가 켜지고 10초 뒤에 첫 실행
    @Scheduled(fixedDelay = 300_000, initialDelay = 10_000)
    public void pollDisclosures() {
        try {
            collectService.collect();
        } catch (DartApiException e) {
            // Why: DART 오류(한도 초과 등)는 이번 회차만 건너뛰고 5분 뒤에 다시 한다
            log.error("공시 수집 실패: {}", e.getMessage());
        } catch (Exception e) {
            log.error("공시 수집 중 예상하지 못한 오류", e);
        }
    }

    // Why: 새로 상장한 회사를 반영한다. 매주 월요일 오전 6시 41분(한국 시간), 장 시작 전
    @Scheduled(cron = "0 41 6 * * MON", zone = "Asia/Seoul")
    public void syncCompaniesWeekly() {
        try {
            companySyncService.sync();
        } catch (Exception e) {
            log.error("회사 목록 동기화 실패", e);
        }
    }
}
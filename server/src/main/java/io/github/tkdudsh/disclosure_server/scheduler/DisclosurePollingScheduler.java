package io.github.tkdudsh.disclosure_server.scheduler;

import io.github.tkdudsh.disclosure_server.client.DartApiException;
import io.github.tkdudsh.disclosure_server.service.CompanySyncService;
import io.github.tkdudsh.disclosure_server.service.DetailProcessService;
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
    private final DetailProcessService detailProcessService;   // 추가
    private final CompanySyncService companySyncService;

    @Scheduled(fixedDelay = 300_000, initialDelay = 10_000)
    public void pollDisclosures() {
        try {
            collectService.collect();
        } catch (DartApiException e) {
            log.error("공시 수집 실패: {}", e.getMessage());
        } catch (Exception e) {
            log.error("공시 수집 중 예상하지 못한 오류", e);
        }

        // Why: 수집이 실패해도 이미 쌓인 대기 공시는 처리한다. 그래서 try를 따로 둔다
        try {
            detailProcessService.processPending();
        } catch (Exception e) {
            log.error("상세 처리 중 예상하지 못한 오류", e);
        }
    }
}
package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Device;
import io.github.tkdudsh.disclosure_server.entity.DeviceSettings;
import io.github.tkdudsh.disclosure_server.entity.DeviceStock;
import io.github.tkdudsh.disclosure_server.entity.NotificationLog;
import io.github.tkdudsh.disclosure_server.entity.PushKind;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// Why: 새 표 3개가 엔티티와 맞는지, 중복을 DB가 막는지 실제 MySQL로 확인한다
@SpringBootTest
@Transactional   // Why: 넣은 가짜 기기는 테스트가 끝나면 모두 되돌린다
class PushTablesRepositoryTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 24, 10, 0);
    private static final DeviceSettings SETTINGS = new DeviceSettings(true, false, true, false);

    @Autowired DeviceRepository deviceRepository;
    @Autowired DeviceStockRepository deviceStockRepository;
    @Autowired NotificationLogRepository notificationLogRepository;
    @Autowired EntityManager entityManager;

    private Device save(String token) {
        return deviceRepository.saveAndFlush(new Device(token, "ios", SETTINGS, NOW));
    }

    @Test
    void 저장한_값을_DB에서_다시_읽는다() {
        Long id = save("ExponentPushToken[test-read]").getId();
        deviceStockRepository.saveAndFlush(new DeviceStock(id, "005930"));
        notificationLogRepository.saveAndFlush(
                new NotificationLog(id, PushKind.DEADLINE_DAY_OF, "T0000000000301", NOW));
        entityManager.clear();   // Why: 메모리가 아니라 DB에서 다시 읽게 한다

        Device saved = deviceRepository.findByPushToken("ExponentPushToken[test-read]").orElseThrow();

        assertThat(saved.getSettings()).isEqualTo(SETTINGS);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(deviceStockRepository.existsById(new DeviceStock.Key(id, "005930"))).isTrue();
        assertThat(notificationLogRepository.count()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void 토큰은_대소문자를_구분한다() {
        save("ExponentPushToken[test-AbC]");
        save("ExponentPushToken[test-abc]");

        assertThat(deviceRepository.findByPushToken("ExponentPushToken[test-AbC]")).isPresent();
    }

    @Test
    void 같은_토큰은_두_번_저장할_수_없다() {
        save("ExponentPushToken[test-dup]");

        assertThatThrownBy(() -> save("ExponentPushToken[test-dup]"))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void 같은_기기에_같은_알림은_한_번만_기록된다() {
        Long id = save("ExponentPushToken[test-log]").getId();
        notificationLogRepository.saveAndFlush(
                new NotificationLog(id, PushKind.NEW_DISCLOSURE, "T0000000000302", NOW));

        assertThatThrownBy(() -> notificationLogRepository.saveAndFlush(
                new NotificationLog(id, PushKind.NEW_DISCLOSURE, "T0000000000302", NOW)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}

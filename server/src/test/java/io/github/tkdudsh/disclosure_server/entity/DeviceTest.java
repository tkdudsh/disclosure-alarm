package io.github.tkdudsh.disclosure_server.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

// Why: DB 없이 새 기기의 처음 상태를 확인한다
class DeviceTest {

    @Test
    void 새_기기는_사용_중이고_마지막_접속은_지금() {
        LocalDateTime now = LocalDateTime.of(2026, 12, 24, 10, 0);
        DeviceSettings settings = new DeviceSettings(true, false, true, false);

        Device device = new Device("ExponentPushToken[abc]", "android", settings, now);

        assertThat(device.getSettings()).isEqualTo(settings);
        assertThat(device.getLastSeenAt()).isEqualTo(now);
        assertThat(device.getDisabledAt()).isNull();
    }
}

package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.DeviceRegisterRequest;
import io.github.tkdudsh.disclosure_server.entity.Device;
import io.github.tkdudsh.disclosure_server.entity.DeviceStock;
import io.github.tkdudsh.disclosure_server.repository.DeviceRepository;
import io.github.tkdudsh.disclosure_server.repository.DeviceStockRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Why: "지우고 다시 넣기"가 실제 MySQL에서 맞게 동작하는지 확인한다
@SpringBootTest
@Transactional
class DeviceServiceDbTest {

    private static final String TOKEN = "ExponentPushToken[test-service]";

    @Autowired DeviceService deviceService;
    @Autowired DeviceRepository deviceRepository;
    @Autowired DeviceStockRepository deviceStockRepository;
    @Autowired EntityManager entityManager;

    private void register(String... codes) {
        deviceService.register(new DeviceRegisterRequest(TOKEN, "ios", List.of(codes),
                new DeviceRegisterRequest.Settings(true, true, true, true)));
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void 다시_등록하면_종목이_통째로_바뀌고_해제하면_사라진다() {
        register("005930", "000660");
        register("000660", "035420");

        Device device = deviceRepository.findByPushToken(TOKEN).orElseThrow();
        assertThat(deviceStockRepository.existsById(new DeviceStock.Key(device.getId(), "005930"))).isFalse();
        assertThat(deviceStockRepository.existsById(new DeviceStock.Key(device.getId(), "000660"))).isTrue();
        assertThat(deviceStockRepository.existsById(new DeviceStock.Key(device.getId(), "035420"))).isTrue();

        deviceService.unregister(TOKEN);
        entityManager.flush();
        entityManager.clear();

        assertThat(deviceRepository.findByPushToken(TOKEN)).isEmpty();
        assertThat(deviceStockRepository.existsById(new DeviceStock.Key(device.getId(), "035420"))).isFalse();
    }
}

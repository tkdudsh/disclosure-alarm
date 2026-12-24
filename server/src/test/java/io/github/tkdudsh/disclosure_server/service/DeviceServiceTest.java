package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.DeviceRegisterRequest;
import io.github.tkdudsh.disclosure_server.entity.Device;
import io.github.tkdudsh.disclosure_server.entity.DeviceSettings;
import io.github.tkdudsh.disclosure_server.entity.DeviceStock;
import io.github.tkdudsh.disclosure_server.push.DeviceRequestException;
import io.github.tkdudsh.disclosure_server.repository.DeviceRepository;
import io.github.tkdudsh.disclosure_server.repository.DeviceStockRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

// Why: DB 없이 "검사, 새로 만들기, 갱신, 삭제" 규칙을 확인한다
class DeviceServiceTest {

    private static final String TOKEN = "ExponentPushToken[abc]";
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    // Why: 오늘을 고정한다. UTC 01:00은 한국 10:00
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-24T01:00:00Z"), SEOUL);
    private static final DeviceRegisterRequest.Settings SETTINGS =
            new DeviceRegisterRequest.Settings(true, false, true, false);

    private final DeviceRepository devices = mock(DeviceRepository.class);
    private final DeviceStockRepository stocks = mock(DeviceStockRepository.class);
    private final DeviceService service = new DeviceService(devices, stocks, CLOCK);

    private DeviceRegisterRequest request(List<String> codes) {
        return new DeviceRegisterRequest(TOKEN, "android", codes, SETTINGS);
    }

    @Test
    void 처음_보는_토큰은_새로_만들고_종목은_중복_없이_저장한다() {
        when(devices.findByPushToken(TOKEN)).thenReturn(Optional.empty());
        when(devices.save(any())).thenAnswer(i -> i.getArgument(0));

        service.register(request(List.of("005930", "000660", "005930")));

        ArgumentCaptor<Device> device = ArgumentCaptor.forClass(Device.class);
        verify(devices).save(device.capture());
        assertThat(device.getValue().getLastSeenAt()).isEqualTo(LocalDateTime.of(2026, 12, 24, 10, 0));
        assertThat(device.getValue().getSettings()).isEqualTo(new DeviceSettings(true, false, true, false));
        verify(stocks, times(2)).save(any(DeviceStock.class));
    }

    @Test
    void 같은_토큰이면_갱신하고_다시_사용_중으로_만들며_종목을_통째로_바꾼다() {
        Device existing = new Device(TOKEN, "ios", new DeviceSettings(false, false, false, false),
                LocalDateTime.of(2026, 1, 1, 0, 0));
        existing.disable(LocalDateTime.of(2026, 2, 1, 0, 0));
        when(devices.findByPushToken(TOKEN)).thenReturn(Optional.of(existing));

        service.register(request(List.of()));

        assertThat(existing.getPlatform()).isEqualTo("android");
        assertThat(existing.getSettings()).isEqualTo(new DeviceSettings(true, false, true, false));
        assertThat(existing.getDisabledAt()).isNull();
        assertThat(existing.getLastSeenAt()).isEqualTo(LocalDateTime.of(2026, 12, 24, 10, 0));
        verify(devices, never()).save(any());
        verify(stocks).deleteByDeviceId(existing.getId());
        verify(stocks, never()).save(any());
    }

    private void assertRejected(DeviceRegisterRequest request, String code) {
        assertThatThrownBy(() -> service.register(request))
                .isInstanceOfSatisfying(DeviceRequestException.class,
                        e -> assertThat(e.getCode()).isEqualTo(code));
    }

    @Test
    void 잘못된_요청은_저장하지_않고_code로_알린다() {
        List<String> fiftyOne = IntStream.range(0, 51).mapToObj(i -> String.format("%06d", i)).toList();

        assertRejected(new DeviceRegisterRequest("abc", "ios", List.of(), SETTINGS), "INVALID_PUSH_TOKEN");
        assertRejected(new DeviceRegisterRequest(TOKEN, "web", List.of(), SETTINGS), "INVALID_PLATFORM");
        assertRejected(request(null), "INVALID_STOCK_CODE");
        assertRejected(request(List.of("12345")), "INVALID_STOCK_CODE");
        assertRejected(request(fiftyOne), "TOO_MANY_STOCKS");
        assertRejected(new DeviceRegisterRequest(TOKEN, "ios", List.of(), null), "INVALID_SETTINGS");
        assertRejected(new DeviceRegisterRequest(TOKEN, "ios", List.of(),
                new DeviceRegisterRequest.Settings(true, null, true, true)), "INVALID_SETTINGS");
        verifyNoInteractions(devices, stocks);
    }

    @Test
    void 해제하면_기기와_종목을_지우고_모르는_토큰은_그냥_넘어간다() {
        Device existing = new Device(TOKEN, "ios", new DeviceSettings(true, true, true, true),
                LocalDateTime.of(2026, 1, 1, 0, 0));
        when(devices.findByPushToken(TOKEN)).thenReturn(Optional.of(existing), Optional.empty());

        service.unregister(TOKEN);
        service.unregister(TOKEN);

        verify(stocks, times(1)).deleteByDeviceId(existing.getId());
        verify(devices, times(1)).delete(existing);
    }
}

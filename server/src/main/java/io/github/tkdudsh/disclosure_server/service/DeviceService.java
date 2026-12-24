package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.controller.dto.DeviceRegisterRequest;
import io.github.tkdudsh.disclosure_server.entity.Device;
import io.github.tkdudsh.disclosure_server.entity.DeviceSettings;
import io.github.tkdudsh.disclosure_server.entity.DeviceStock;
import io.github.tkdudsh.disclosure_server.push.DeviceRequestException;
import io.github.tkdudsh.disclosure_server.push.PushTokens;
import io.github.tkdudsh.disclosure_server.repository.DeviceRepository;
import io.github.tkdudsh.disclosure_server.repository.DeviceStockRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

// Why: 저장을 하는 서비스라 읽기 전용인 AppQueryService와 나눈다
@Slf4j
@Service
@Transactional   // Why: "종목 지우고 다시 넣기"가 중간에 실패하면 모두 되돌린다
public class DeviceService {

    private static final Set<String> PLATFORMS = Set.of("ios", "android");
    // Why: 최근에 상장한 종목코드에는 영문자가 섞이기도 한다
    private static final Pattern STOCK_CODE = Pattern.compile("[0-9A-Z]{6}");

    private final DeviceRepository deviceRepository;
    private final DeviceStockRepository deviceStockRepository;
    private final Clock clock;

    @Autowired
    public DeviceService(DeviceRepository deviceRepository, DeviceStockRepository deviceStockRepository) {
        this(deviceRepository, deviceStockRepository, Clock.system(ZoneId.of("Asia/Seoul")));
    }

    // Why: 테스트에서 시각을 고정한다 (EventExplainer와 같은 방식)
    DeviceService(DeviceRepository deviceRepository, DeviceStockRepository deviceStockRepository, Clock clock) {
        this.deviceRepository = deviceRepository;
        this.deviceStockRepository = deviceStockRepository;
        this.clock = clock;
    }

    public void register(DeviceRegisterRequest request) {
        // Why: 모두 검사한 뒤에 저장한다. 절반만 저장되지 않는다
        String token = requireToken(request.pushToken());
        if (request.platform() == null || !PLATFORMS.contains(request.platform())) {
            throw new DeviceRequestException("INVALID_PLATFORM", "platform은 ios 또는 android여야 해요");
        }
        Set<String> codes = requireStockCodes(request.stockCodes());
        DeviceSettings settings = requireSettings(request.settings());

        LocalDateTime now = LocalDateTime.now(clock);
        Device device = deviceRepository.findByPushToken(token).orElse(null);
        if (device == null) {
            device = deviceRepository.save(new Device(token, request.platform(), settings, now));
        } else {
            device.refresh(request.platform(), settings, now);
        }
        // Why: 앱의 목록이 기준이다. 빠진 종목을 하나씩 비교하지 않고 통째로 바꾼다
        deviceStockRepository.deleteByDeviceId(device.getId());
        for (String code : codes) {
            deviceStockRepository.save(new DeviceStock(device.getId(), code));
        }
        log.info("기기 등록: {} (종목 {}개)", PushTokens.mask(token), codes.size());
    }

    public void unregister(String pushToken) {
        String token = requireToken(pushToken);
        // Why: 이미 없는 기기를 지워 달라는 것은 오류가 아니다. 앱이 다시 눌러도 성공한다
        deviceRepository.findByPushToken(token).ifPresent(device -> {
            deviceStockRepository.deleteByDeviceId(device.getId());
            deviceRepository.delete(device);   // Why: 알림 기록은 DB의 ON DELETE CASCADE가 지운다
            log.info("기기 해제: {}", PushTokens.mask(token));
        });
    }

    private static String requireToken(String token) {
        if (!PushTokens.isValid(token)) {
            throw new DeviceRequestException("INVALID_PUSH_TOKEN", "푸시 토큰 형식이 맞지 않아요");
        }
        return token;
    }

    private static Set<String> requireStockCodes(List<String> codes) {
        if (codes == null || codes.stream().anyMatch(c -> c == null || !STOCK_CODE.matcher(c).matches())) {
            throw new DeviceRequestException("INVALID_STOCK_CODE", "stockCodes는 6자리 종목코드 목록이어야 해요");
        }
        Set<String> unique = new LinkedHashSet<>(codes);
        if (unique.size() > AppQueryService.MAX_STOCKS) {   // Why: 알림 조회와 같은 한도를 쓴다
            throw new DeviceRequestException("TOO_MANY_STOCKS",
                    "종목은 " + AppQueryService.MAX_STOCKS + "개까지 등록할 수 있어요");
        }
        return unique;
    }

    private static DeviceSettings requireSettings(DeviceRegisterRequest.Settings s) {
        if (s == null || s.deadlineAlerts() == null || s.notifyDayBefore() == null
                || s.notifyDayOf() == null || s.newDisclosureAlerts() == null) {
            throw new DeviceRequestException("INVALID_SETTINGS", "알림 설정 4개가 모두 있어야 해요");
        }
        return new DeviceSettings(s.deadlineAlerts(), s.notifyDayBefore(), s.notifyDayOf(), s.newDisclosureAlerts());
    }
}

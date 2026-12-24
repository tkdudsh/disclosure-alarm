package io.github.tkdudsh.disclosure_server.controller.dto;

import java.util.List;

// Why: 앱이 보내는 JSON 모양 그대로다
public record DeviceRegisterRequest(
        String pushToken,
        String platform,
        List<String> stockCodes,
        Settings settings
) {

    // Why: boolean이 아니라 Boolean이어야 빠진 값을 false로 착각하지 않고 잘못된 요청으로 알 수 있다
    public record Settings(
            Boolean deadlineAlerts,
            Boolean notifyDayBefore,
            Boolean notifyDayOf,
            Boolean newDisclosureAlerts
    ) {
    }
}

package io.github.tkdudsh.disclosure_server.entity;

import jakarta.persistence.Embeddable;

// Why: 앱이 보내는 settings 모양 그대로 묶는다. DB에서는 device 표의 칸 4개다
@Embeddable
public record DeviceSettings(
        boolean deadlineAlerts,       // 마감 알림 전체
        boolean notifyDayBefore,      // 전날 저녁 알림
        boolean notifyDayOf,          // 당일 아침 알림
        boolean newDisclosureAlerts   // 새 공시 알림
) {
}

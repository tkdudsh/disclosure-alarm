package io.github.tkdudsh.disclosure_server.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

// Why: 로그인이 없어서 휴대폰 한 대를 Expo 푸시 토큰으로 구분한다. 사용자 기준인 DeviceToken과는 다른 표다
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Device {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 255, nullable = false, unique = true)
    private String pushToken;

    @Column(length = 10, nullable = false)
    private String platform;   // ios, android

    @Embedded
    private DeviceSettings settings;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private LocalDateTime lastSeenAt;   // Why: 앱이 마지막으로 등록·갱신한 시각

    private LocalDateTime disabledAt;   // Why: Expo가 토큰이 무효라고 하면 채운다. null이면 사용 중

    public Device(String pushToken, String platform, DeviceSettings settings, LocalDateTime now) {
        this.pushToken = pushToken;
        this.platform = platform;
        this.settings = settings;
        this.lastSeenAt = now;
    }

    // Why: 앱이 다시 등록했다는 것은 토큰이 살아 있다는 뜻이라 disabledAt을 지운다
    public void refresh(String platform, DeviceSettings settings, LocalDateTime now) {
        this.platform = platform;
        this.settings = settings;
        this.lastSeenAt = now;
        this.disabledAt = null;
    }

    // Why: 지우지 않고 표시만 한다. 앱이 다시 등록하면 되살아난다
    public void disable(LocalDateTime now) {
        this.disabledAt = now;
    }
}

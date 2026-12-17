package io.github.tkdudsh.disclosure_server.entity;

// NotificationStatus.java
// Why: 실패한 알림만 골라 다시 보내려면 상태가 필요하다
public enum NotificationStatus {
    PENDING,  // 저장됨, 아직 안 보냄
    SENT,     // 보냄
    FAILED    // 3번 재시도 후 실패
}
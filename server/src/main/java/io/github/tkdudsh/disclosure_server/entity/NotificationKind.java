package io.github.tkdudsh.disclosure_server.entity;

// NotificationKind.java
public enum NotificationKind {
    DISCLOSURE,  // 공시가 떴을 때 바로 보내는 알림
    SCHEDULE,    // 매일 아침 일정 알림
    UPDATE       // 발행가·배당금이 바뀌었을 때 갱신 알림
}
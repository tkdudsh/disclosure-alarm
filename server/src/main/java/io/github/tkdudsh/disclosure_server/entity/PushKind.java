package io.github.tkdudsh.disclosure_server.entity;

// Why: NotificationKind는 사용자 알림용으로 이미 다른 뜻이 있어 푸시용을 따로 둔다
public enum PushKind {
    DEADLINE_DAY_BEFORE,   // 내일 마감
    DEADLINE_DAY_OF,       // 오늘 마감
    NEW_DISCLOSURE         // 새 공시
}

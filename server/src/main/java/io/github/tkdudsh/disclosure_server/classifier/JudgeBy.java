package io.github.tkdudsh.disclosure_server.classifier;

// Why: 같은 서식이라도 등급을 정하는 방법이 다르다. 알림 문구와 2-6 처리가 이 값에 따라 갈린다
public enum JudgeBy {
    FIXED,        // 고정: 서식명만으로 등급 확정
    DETAIL,       // 상세 확인: 상세 API의 정해진 칸으로 2-6에서 확정
    NOTICE_ONLY   // 안내만: 크기·심각도는 판단하지 않고 사실 + 원문 링크만
}
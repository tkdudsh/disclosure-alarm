package io.github.tkdudsh.disclosure_server.entity;

// Why: 상세 API 처리 진행 상태. 처리기가 다시 돌아도 같은 공시를 두 번 처리하지 않게 한다
public enum DetailStatus {
    PENDING,   // 대기: 상세 API를 아직 안 봤다
    DONE,      // 완료: 사건·일정·확정 등급 저장
    NO_DATA,   // 상세 API 응답에 이 접수번호가 없다 → 임시 등급 그대로
    FAILED     // 칸 이름이 다르거나 처음 보는 값 → 사람이 로그를 보고 고친다
}
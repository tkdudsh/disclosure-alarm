package io.github.tkdudsh.disclosure_server.entity;

// 공시와 사건의 알림 등급, 테이블의 GRADE 칸에 이 이름 그대로 저장된다.


public enum Grade {
    RISK, //위험
    DECISION, //결정 필요
    INFOO,  // 안내
    NOISE, //소음(알림없음)
    UNCLASSIFIED // 규칙에 없는 제목(사람이 보고 규칙 추가)
}

package io.github.tkdudsh.disclosure_server.entity;// 발행가, 배당금은 예정에서 확정으로 바뀐다. 화면에 예정/ 확정을 보여주는 기준

public enum EventStatus {
    PLANNED,
    CONFIRMED,
    CANCELLED
}
package io.github.tkdudsh.disclosure_server.controller.dto;

// Why: 앱의 공통 오류 모양 {code, message}
public record ApiErrorResponse(String code, String message) {
}

package io.github.tkdudsh.disclosure_server.controller.dto;

// Why: 앱이 code로 오류 종류를 알아보고, message는 화면에 그대로 보여 줄 수 있다
public record DocumentErrorResponse(String code, String message) {
}

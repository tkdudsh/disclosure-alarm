package io.github.tkdudsh.disclosure_server.document;

import org.springframework.http.HttpStatus;

// Why: 앱은 message가 아니라 이 이름(code)을 보고 화면을 고른다
public enum DocumentError {
    DISCLOSURE_NOT_FOUND(HttpStatus.NOT_FOUND, "없는 공시예요"),
    DART_NO_DATA(HttpStatus.NOT_FOUND, "DART에 원문 데이터가 없어요"),          // DART 013
    DART_NO_FILE(HttpStatus.NOT_FOUND, "DART에 원문 파일이 없어요"),            // DART 014
    DART_ERROR(HttpStatus.BAD_GATEWAY, "지금은 원문을 가져올 수 없어요");       // Why: 잠시 뒤 다시 해 볼 수 있는 오류

    private final HttpStatus status;
    private final String message;

    DocumentError(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public HttpStatus status() {
        return status;
    }

    public String message() {
        return message;
    }
}

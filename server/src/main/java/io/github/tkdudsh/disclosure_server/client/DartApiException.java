package io.github.tkdudsh.disclosure_server.client;

// Why: DART 오류를 다른 오류와 구분해서 잡기 위한 우리 전용 예외
// Why: RuntimeException이라 부르는 쪽마다 try를 강제하지 않고, 스케줄러(2-5)에서 한 번에 잡는다
public class DartApiException extends RuntimeException {

    private final String status;

    public DartApiException(String message, String status) {
        super("DART 오류 [" + status + "] " + message);
        this.status = status;
    }

    public String getStatus() {
        return status;
    }
}
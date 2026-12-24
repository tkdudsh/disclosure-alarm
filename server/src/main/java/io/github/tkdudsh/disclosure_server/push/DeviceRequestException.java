package io.github.tkdudsh.disclosure_server.push;

// Why: 앱이 code로 어떤 값이 잘못됐는지 알 수 있게 한다
public class DeviceRequestException extends RuntimeException {

    private final String code;

    public DeviceRequestException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}

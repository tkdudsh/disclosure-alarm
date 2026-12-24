package io.github.tkdudsh.disclosure_server.push;

import java.util.regex.Pattern;

// Why: 토큰 검사와 가리기를 한 곳에 둔다
public final class PushTokens {

    private static final Pattern FORMAT = Pattern.compile("(ExponentPushToken|ExpoPushToken)\\[[^\\[\\]\\s]+]");
    private static final int MAX_LENGTH = 255;   // Why: DB 칸의 길이

    private PushTokens() { }

    public static boolean isValid(String token) {
        return token != null && token.length() <= MAX_LENGTH && FORMAT.matcher(token).matches();
    }

    // Why: 토큰을 알면 그 기기 정보를 바꿀 수 있어 로그에는 괄호 안의 앞 4글자만 남긴다
    public static String mask(String token) {
        if (token == null) return "(없음)";
        String inner = token.substring(token.indexOf('[') + 1);
        return inner.substring(0, Math.min(4, inner.length())) + "…";
    }
}

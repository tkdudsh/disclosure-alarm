package io.github.tkdudsh.disclosure_server.client;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Why: 글자 → 타입 변환 규칙을 한 곳에 모은다. 저장하는 값이 없어서 static 메서드로 둔다
public final class DartValueParser {

    // Why: "2026년 12월 16일"과 "2027년 1월 5일"처럼 한 자리·두 자리 월일을 모두 잡는다
    private static final Pattern KOREAN_DATE =
            Pattern.compile("(\\d{4})년\\s*(\\d{1,2})월\\s*(\\d{1,2})일");
    private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");

    private DartValueParser() { }   // Why: 객체를 만들 필요가 없는 도구 클래스라 생성자를 막는다

    /** DART에서 "값 없음"을 뜻하는 글자인지 */
    public static boolean isEmpty(String value) {
        return value == null || value.isBlank() || value.trim().equals("-");
    }

    /** "20261216", "2026-12-31", "2026년 12월 16일" → LocalDate. 값 없음은 null */
    public static LocalDate parseDate(String value) {
        if (isEmpty(value)) {
            return null;
        }
        String v = value.trim();
        if (v.matches("\\d{8}")) {                 // 목록 API
            return LocalDate.parse(v, YMD);
        }
        if (v.matches("\\d{4}-\\d{2}-\\d{2}")) {   // 배당 원문
            return LocalDate.parse(v);
        }
        Matcher m = KOREAN_DATE.matcher(v);
        if (m.find()) {                            // 상세 API
            return LocalDate.of(
                    Integer.parseInt(m.group(1)),
                    Integer.parseInt(m.group(2)),
                    Integer.parseInt(m.group(3)));
        }
        // Why: 모르는 형식을 조용히 null로 넘기면 마감일이 사라진다. 바로 알 수 있게 오류를 낸다
        throw new IllegalArgumentException("알 수 없는 날짜 형식: " + value);
    }

    /** "6,579,000" → 6579000. 값 없음은 null */
    public static Long parseLong(String value) {
        if (isEmpty(value)) {
            return null;
        }
        return Long.parseLong(value.replace(",", "").trim());   // Why: 쉼표가 있으면 숫자로 바꿀 수 없어서 먼저 뺀다
    }

    /** "38.87386" → BigDecimal. 값 없음은 null */
    public static BigDecimal parseDecimal(String value) {
        if (isEmpty(value)) {
            return null;
        }
        return new BigDecimal(value.replace(",", "").trim());
    }
}
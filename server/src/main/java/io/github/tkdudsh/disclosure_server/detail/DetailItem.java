package io.github.tkdudsh.disclosure_server.detail;

import io.github.tkdudsh.disclosure_server.client.DartValueParser;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

// Why: 상세 API 한 줄. 값을 꺼낼 때 칸 이름이 실제로 있는지 검사한다
public record DetailItem(
        Map<String, String> fields,
        String rawJson          // Why: 사건에 원본 응답을 그대로 저장한다 (corporate_event.raw_json)
) {

    /** 글자 값. "-"나 빈칸은 값 없음(null) */
    public String text(String key) {
        // Why: 칸 이름을 잘못 적으면 조용히 null이 되어 "일정 없음"으로 오판한다. 그래서 바로 오류를 낸다
        if (!fields.containsKey(key)) {
            throw new IllegalStateException("상세 API에 없는 칸: " + key);
        }
        String value = fields.get(key);
        if (value == null) {
            return null;
        }
        value = value.trim();
        return value.isEmpty() || value.equals("-") ? null : value;
    }

    public LocalDate date(String key) {
        String value = text(key);
        return value == null ? null : DartValueParser.parseDate(value);
    }

    public Long number(String key) {
        String value = text(key);
        return value == null ? null : DartValueParser.parseLong(value);
    }

    public BigDecimal decimal(String key) {
        String value = text(key);
        return value == null ? null : DartValueParser.parseDecimal(value);
    }


    /** "2027년 01월 21일 ~ 2027년 01월 22일"의 시작일 */
    public LocalDate periodStart(String key) {
        String[] parts = splitPeriod(key);
        return parts == null ? null : DartValueParser.parseDate(parts[0]);
    }

    /** 기간의 끝날. 하루짜리면 null */
    public LocalDate periodEnd(String key) {
        String[] parts = splitPeriod(key);
        return parts == null || parts.length < 2 ? null : DartValueParser.parseDate(parts[1]);
    }

    private String[] splitPeriod(String key) {
        String value = text(key);
        if (value == null) {
            return null;
        }
        String[] parts = value.split("~");
        // Why: "~"가 두 번 이상이면 어느 날짜가 시작·끝인지 알 수 없다. 추측하지 않고 오류
        if (parts.length > 2) {
            throw new IllegalStateException("기간 형식이 이상함: " + key + " = " + value);
        }
        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].trim();
        }
        return parts;
    }

}
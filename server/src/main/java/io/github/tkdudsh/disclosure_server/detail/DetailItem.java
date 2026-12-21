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
}
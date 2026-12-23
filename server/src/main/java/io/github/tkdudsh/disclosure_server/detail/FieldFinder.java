package io.github.tkdudsh.disclosure_server.detail;

import java.util.Map;

// 2-6g: 원문 칸을 느슨하게 찾는다. 회사마다 띄어쓰기와 칸 이름이 조금씩 다르다
final class FieldFinder {

    private FieldFinder() {
    }

    // Why: "공개매수 기간"과 "공개매수기간"을 같은 칸으로 본다
    static String normalize(String key) {
        return key.replaceAll("\\s+", "");
    }

    // Why: 후보 중 처음 찾은 값. 없거나 "-"·빈칸이면 null (선택 칸용)
    static String find(Map<String, String> fields, String... candidates) {
        for (String candidate : candidates) {
            String want = normalize(candidate);
            for (Map.Entry<String, String> e : fields.entrySet()) {
                if (!normalize(e.getKey()).equals(want)) {
                    continue;
                }
                String value = e.getValue() == null ? "" : e.getValue().trim();
                if (!value.isEmpty() && !value.equals("-")) {
                    return value;
                }
            }
        }
        return null;
    }

    // Why: 필수 칸. 없으면 추측하지 않고 멈춘다 → FAILED
    static String require(Map<String, String> fields, String... candidates) {
        String value = find(fields, candidates);
        if (value == null) {
            throw new IllegalStateException("필수 칸 없음: " + String.join(" / ", candidates));
        }
        return value;
    }
}
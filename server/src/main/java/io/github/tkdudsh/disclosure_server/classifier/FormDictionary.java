package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.entity.EventType;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component   // Why: 서버가 켜질 때 한 번만 읽어서 계속 쓴다
public class FormDictionary {

    private static final String PATH = "/rules/form-grades.csv";

    private final Map<String, FormRule> rules;

    public FormDictionary() {
        this.rules = load();
    }

    /** 서식 키가 정확히 일치하는 규칙 → 없으면 괄호 앞 서식명 규칙 → 없으면 빈 값 */
    public Optional<FormRule> find(ParsedTitle title) {
        FormRule exact = rules.get(title.formKey());
        if (exact != null) {
            return Optional.of(exact);
        }
        return Optional.ofNullable(rules.get(title.baseForm()));
    }

    public int size() {
        return rules.size();
    }

    private static Map<String, FormRule> load() {
        InputStream in = FormDictionary.class.getResourceAsStream(PATH);
        if (in == null) {
            throw new IllegalStateException("사전 파일이 없음: " + PATH);
        }

        Map<String, FormRule> map = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                line = line.replace("\uFEFF", "").trim();   // Why: 파일 맨 앞 BOM 글자를 지운다
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                String[] cols = line.split("\\|", 5);   // Why: 5칸까지만 자른다. 메모에 쉼표가 있어도 된다
                if (cols.length < 4) {
                    throw new IllegalStateException(lineNo + "번째 줄 칸이 부족함: " + line);
                }

                String key = cols[0].trim();
                Grade grade = Grade.valueOf(cols[1].trim());
                EventType eventType = cols[2].isBlank() ? null : EventType.valueOf(cols[2].trim());
                JudgeBy judgeBy = JudgeBy.valueOf(cols[3].trim());

                // Why: 같은 서식이 두 번 있으면 어느 줄이 맞는지 알 수 없다. 바로 멈춘다
                if (map.put(key, new FormRule(grade, eventType, judgeBy)) != null) {
                    throw new IllegalStateException(lineNo + "번째 줄 서식이 중복됨: " + key);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("사전 파일을 읽지 못함", e);
        }
        return Map.copyOf(map);   // Why: 읽은 뒤에는 바꿀 수 없는 Map으로 만든다
    }
}
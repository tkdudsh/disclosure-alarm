package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.entity.Grade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component   // Why: 2-5 수집 스케줄러에서 주입받아 쓴다
@RequiredArgsConstructor   // Why: final 필드(사전)를 받는 생성자를 Lombok이 만들고, Spring이 주입한다
public class DisclosureClassifier {

    private final FormDictionary dictionary;

    public Classification classify(String reportNm) {
        // Why: 제목을 접두어·서식 키·꼬리표·메모로 나눈다 (수집과 같은 파서를 써야 키가 똑같다)
        ParsedTitle title = TitleParser.parse(reportNm);

        return dictionary.find(title)
                .map(rule -> new Classification(
                        lowerIfSubsidiary(rule.grade(), title),
                        rule.eventType(),
                        rule.judgeBy(),
                        title.amended(),
                        title.formKey()))
                // Why: 사전에 없으면 추측하지 않고 미분류로 보류한다
                .orElseGet(() -> new Classification(
                        Grade.UNCLASSIFIED, null, null, title.amended(), title.formKey()));
    }

    // Why: 자회사·종속회사 일은 내 주식에 직접 영향이 작다. 위험·결정 필요를 안내로 낮춘다
    private Grade lowerIfSubsidiary(Grade grade, ParsedTitle title) {
        if (title.subsidiary() && (grade == Grade.RISK || grade == Grade.DECISION)) {
            return Grade.INFO;
        }
        return grade;
    }
}
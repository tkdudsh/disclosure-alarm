package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.entity.Grade;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

import static org.assertj.core.api.Assertions.assertThat;

class GoldenSetTest {

    private final DisclosureClassifier classifier = new DisclosureClassifier(new FormDictionary());

    // Why: 정답표 파일의 한 줄 = 테스트 한 번. 첫 줄(칸 이름)은 건너뛴다
    @ParameterizedTest(name = "{0} → {1}")
    @CsvFileSource(resources = "/golden-titles.csv", delimiter = '|', numLinesToSkip = 1)
    void 정답표와_일치한다(String title, Grade grade, JudgeBy judgeBy) {
        Classification result = classifier.classify(title);

        assertThat(result.grade()).isEqualTo(grade);
        assertThat(result.judgeBy()).isEqualTo(judgeBy);
    }
}
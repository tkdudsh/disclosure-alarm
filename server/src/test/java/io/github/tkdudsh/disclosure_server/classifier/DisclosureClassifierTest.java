package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.entity.Grade;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DisclosureClassifierTest {

    // Why: Spring 없이 직접 만든다. 사전은 classpath의 실제 CSV를 읽는다
    private final DisclosureClassifier classifier = new DisclosureClassifier(new FormDictionary());

    @Test
    void 사전_파일을_읽는다() {
        assertThat(new FormDictionary().size()).isGreaterThan(0);
    }

    @Test
    void 사전에_있는_서식은_사전의_등급을_쓴다() {
        Classification r = classifier.classify("대출원리금연체사실발생");

        assertThat(r.grade()).isEqualTo(Grade.RISK);
        assertThat(r.judgeBy()).isEqualTo(JudgeBy.FIXED);
    }

    @Test
    void 사전에_없는_서식은_추측하지_않고_미분류() {
        Classification r = classifier.classify("처음보는서식");

        assertThat(r.grade()).isEqualTo(Grade.UNCLASSIFIED);
        assertThat(r.judgeBy()).isNull();
        assertThat(r.formKey()).isEqualTo("처음보는서식");
    }

    @Test
    void 단어가_겹쳐도_다른_서식이면_걸리지_않는다() {
        // Why: 2-4 방식이면 "연체"가 들어 있어서 위험이 됐다
        assertThat(classifier.classify("연체료부과안내").grade()).isEqualTo(Grade.UNCLASSIFIED);
    }

    @Test
    void 주요사항보고서는_괄호_안까지_일치해야_한다() {
        assertThat(classifier.classify("주요사항보고서(처음보는결정)").grade()).isEqualTo(Grade.UNCLASSIFIED);
    }

    @Test
    void 괄호_앞_서식명으로_한_번_더_찾는다() {
        assertThat(classifier.classify("주식등의대량보유상황보고서(약식)").grade()).isEqualTo(Grade.NOISE);
    }

    @Test
    void 자회사_공시는_안내로_낮춘다() {
        // Why: 로직 확인용 제목. 결정 필요 서식에 종속회사 꼬리표를 붙였다
        Classification r = classifier.classify("주요사항보고서(회사합병결정)(종속회사의주요경영사항)");

        assertThat(r.grade()).isEqualTo(Grade.INFO);
    }

    @Test
    void 안내만_서식은_판단_방식으로_표시된다() {
        Classification r = classifier.classify("주요사항보고서(영업정지)");

        assertThat(r.grade()).isEqualTo(Grade.INFO);
        assertThat(r.judgeBy()).isEqualTo(JudgeBy.NOTICE_ONLY);
    }
}
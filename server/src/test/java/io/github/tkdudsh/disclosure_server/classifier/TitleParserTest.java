package io.github.tkdudsh.disclosure_server.classifier;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TitleParserTest {

    @Test
    void 접두어를_떼고_정정을_표시한다() {
        ParsedTitle t = TitleParser.parse("[기재정정]주요사항보고서(유상증자결정)");

        assertThat(t.formKey()).isEqualTo("주요사항보고서(유상증자결정)");
        assertThat(t.baseForm()).isEqualTo("주요사항보고서");
        assertThat(t.amended()).isTrue();
    }

    @Test
    void 발행조건확정은_정정이_아니다() {
        assertThat(TitleParser.parse("[발행조건확정]증권신고서(지분증권)").amended()).isFalse();
    }

    @Test
    void 자회사_꼬리표를_떼고_표시한다() {
        ParsedTitle t = TitleParser.parse("타법인주식및출자증권처분결정(자회사의 주요경영사항)");

        assertThat(t.formKey()).isEqualTo("타법인주식및출자증권처분결정");
        assertThat(t.subsidiary()).isTrue();
    }

    @Test
    void 메모와_자율공시_꼬리표를_뗀다() {
        // Why: 실제 DART 제목 그대로 (공백 여러 칸 + 메모)
        ParsedTitle t = TitleParser.parse("[기재정정]증권발행결과(자율공시)              (제8회차 CB)");

        assertThat(t.formKey()).isEqualTo("증권발행결과");
        assertThat(t.memo()).isEqualTo("(제8회차 CB)");
        assertThat(t.subsidiary()).isFalse();
    }

    @Test
    void 가운뎃점과_공백을_지운다() {
        assertThat(TitleParser.parse("임원ㆍ주요주주특정증권등소유상황보고서").formKey())
                .isEqualTo("임원주요주주특정증권등소유상황보고서");
    }

    @Test
    void 서식명의_일부인_괄호는_남긴다() {
        ParsedTitle t = TitleParser.parse("분기보고서 (2026.09)");

        assertThat(t.formKey()).isEqualTo("분기보고서(2026.09)");
        assertThat(t.baseForm()).isEqualTo("분기보고서");
    }
}
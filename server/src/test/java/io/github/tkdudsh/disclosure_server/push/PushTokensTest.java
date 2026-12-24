package io.github.tkdudsh.disclosure_server.push;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PushTokensTest {

    @Test
    void Expo_토큰_모양만_받는다() {
        assertThat(PushTokens.isValid("ExponentPushToken[xxxxxxxxxxxxxxxxxxxxxx]")).isTrue();
        assertThat(PushTokens.isValid("ExpoPushToken[ab-_12]")).isTrue();
        for (String bad : new String[]{null, "", "abc", "ExpoPushToken[]", "ExpoPushToken[a b]",
                "ExpoPushToken[a]x", "ExpoPushToken[" + "a".repeat(300) + "]"}) {
            assertThat(PushTokens.isValid(bad)).as("%s", bad).isFalse();
        }
    }

    @Test
    void 로그에는_앞_몇_글자만() {
        assertThat(PushTokens.mask("ExponentPushToken[abcdefghijkl]")).isEqualTo("abcd…");
        assertThat(PushTokens.mask(null)).isEqualTo("(없음)");
    }
}

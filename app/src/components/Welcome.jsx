import Feather from '@expo/vector-icons/Feather';
import { Pressable, ScrollView, StyleSheet, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { colors, radius, size, space } from '../theme';
import Txt from './Txt';

// Why: 내 종목이 없으면 홈에 보여 줄 것이 없어, 무엇을 하는 앱인지와 첫 행동 하나만 보여 준다
export default function Welcome({ onStart }) {
  const insets = useSafeAreaInsets();

  return (
    <View style={[styles.screen, { paddingTop: insets.top }]}>
      {/* Why: 글자를 크게 키운 폰에서는 화면을 넘칠 수 있어 스크롤되게 한다 */}
      <ScrollView contentContainerStyle={styles.content}>
        <View style={styles.message}>
          <Feather name="bell" size={size.welcomeIcon} color={colors.sub} />
          <Txt variant="title">내 종목에 생긴 일, 놓치지 않게 알려드려요</Txt>
          <Txt tone="sub">공시로 확인된 사실만 전해요. 투자 권유가 아니에요.</Txt>
        </View>
        <Pressable style={styles.button} onPress={onStart} accessibilityRole="button">
          <Txt variant="bodyStrong" tone="bg">
            종목 추가하고 시작
          </Txt>
        </Pressable>
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  // Why: flexGrow가 있어야 내용이 적어도 화면 높이를 채워 버튼이 맨 아래에 붙는다
  content: { flexGrow: 1, paddingHorizontal: space.screen, paddingBottom: space.lg },
  message: { flex: 1, justifyContent: 'center', gap: space.md },
  button: {
    minHeight: size.touch,
    alignItems: 'center',
    justifyContent: 'center',
    backgroundColor: colors.text,
    borderRadius: radius.input,
  },
});

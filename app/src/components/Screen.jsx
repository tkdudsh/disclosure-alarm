import { ScrollView, StyleSheet, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { colors, space } from '../theme';

// Why: 모든 화면의 바탕·여백·스크롤을 한 곳에서 정한다
export default function Screen({ children }) {
  const insets = useSafeAreaInsets();

  return (
    // Why: 위 여백을 ScrollView 바깥에 둬야 스크롤한 글이 상태 표시줄 밑으로 지나가지 않는다
    <View style={[styles.screen, { paddingTop: insets.top }]}>
      <ScrollView contentContainerStyle={styles.content}>{children}</ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: space.screen, paddingBottom: space.section },
});

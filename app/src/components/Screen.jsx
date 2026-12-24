import { ScrollView, StyleSheet, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { colors, space } from '../theme';

// Why: 모든 화면의 바탕·여백·스크롤을 한 곳에서 정한다
export default function Screen({ children, bottomInset = false, ...scrollProps }) {
  const insets = useSafeAreaInsets();

  return (
    // Why: 위 여백을 ScrollView 바깥에 둬야 스크롤한 글이 상태 표시줄 밑으로 지나가지 않는다
    <View style={[styles.screen, { paddingTop: insets.top }]}>
      {/* Why: 키보드 동작처럼 화면마다 다른 스크롤 설정은 그대로 넘겨받는다 */}
      <ScrollView
        // Why: 탭 바가 없는 화면은 맨 아래 버튼이 폰의 내비게이션 버튼에 가리지 않게 여백을 더한다
        contentContainerStyle={[styles.content, bottomInset && { paddingBottom: space.section + insets.bottom }]}
        {...scrollProps}
      >
        {children}
      </ScrollView>
    </View>
  );
}

const styles = StyleSheet.create({
  screen: { flex: 1, backgroundColor: colors.bg },
  content: { paddingHorizontal: space.screen, paddingBottom: space.section },
});

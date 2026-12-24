import { StyleSheet, View } from 'react-native';

import { colors, size, space } from '../theme';
import Txt from './Txt';

// Why: 신문 지면처럼 제목 아래 검은 선으로 구역을 나눈다. 모든 섹션이 같이 쓴다
export default function SectionHeader({ title, caption, right }) {
  return (
    <View style={[styles.header, right ? styles.withRight : null]}>
      <Txt variant="title" accessibilityRole="header">
        {title}
      </Txt>
      {caption ? (
        <Txt variant="caption" tone="sub">
          {caption}
        </Txt>
      ) : null}
      {right}
    </View>
  );
}

const styles = StyleSheet.create({
  header: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'baseline',
    paddingBottom: space.sm,
    borderBottomWidth: size.border,
    borderBottomColor: colors.text,
  },
  // Why: 오른쪽에 48 높이 버튼이 오면 그 높이가 여백이 되므로 가운데로 맞추고 아래 여백을 없앤다
  withRight: { alignItems: 'center', paddingBottom: 0 },
});

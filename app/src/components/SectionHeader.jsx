import { StyleSheet, View } from 'react-native';

import { colors, size, space } from '../theme';
import Txt from './Txt';

// Why: 신문 지면처럼 제목 아래 검은 선으로 구역을 나눈다. 모든 섹션이 같이 쓴다
export default function SectionHeader({ title, caption }) {
  return (
    <View style={styles.header}>
      <Txt variant="title" accessibilityRole="header">
        {title}
      </Txt>
      {caption ? (
        <Txt variant="caption" tone="sub">
          {caption}
        </Txt>
      ) : null}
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
});

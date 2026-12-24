import { StyleSheet, View } from 'react-native';

import { colors, size, space } from '../theme';

// Why: 두 섹션의 줄 모양(왼쪽 고정 칸 + 내용 + 오른쪽, 아래 가는 선)이 같아 한 곳에서 만든다
export default function ListRow({ lead, right, children }) {
  return (
    <View style={styles.row}>
      {/* Why: minWidth라서 휴대폰 글자를 키워도 D-day가 잘리지 않는다 */}
      <View style={styles.lead}>{lead}</View>
      <View style={styles.body}>{children}</View>
      {right}
    </View>
  );
}

const styles = StyleSheet.create({
  row: {
    flexDirection: 'row',
    gap: space.sm,
    paddingVertical: space.lg,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colors.line,
  },
  lead: { minWidth: size.leadColumn },
  body: { flex: 1 },
});

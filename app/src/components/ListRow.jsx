import { Pressable, StyleSheet, View } from 'react-native';

import { colors, size, space } from '../theme';

// Why: 목록의 줄 모양(왼쪽 고정 칸 + 내용 + 오른쪽, 아래 가는 선)이 같아 한 곳에서 만든다
export default function ListRow({ lead, right, children, onPress }) {
  const content = (
    <>
      {/* Why: minWidth라서 휴대폰 글자를 키워도 D-day가 잘리지 않는다 */}
      <View style={styles.lead}>{lead}</View>
      <View style={styles.body}>{children}</View>
      {right}
    </>
  );

  // Why: 누를 일이 없는 줄(일정)은 버튼으로 만들지 않는다. 화면 읽기가 "사용 안 함"이라고 읽지 않는다
  if (!onPress) return <View style={styles.row}>{content}</View>;

  return (
    <Pressable
      // Why: 누르는 동안 바탕색만 바꾼다. 그림자나 크기 변화는 쓰지 않는다
      style={({ pressed }) => [styles.row, pressed && styles.pressed]}
      onPress={onPress}
      accessibilityRole="button"
    >
      {content}
    </Pressable>
  );
}

const styles = StyleSheet.create({
  row: {
    flexDirection: 'row',
    gap: space.sm,
    minHeight: size.touch,
    paddingVertical: space.lg,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colors.line,
  },
  pressed: { backgroundColor: colors.pressed },
  lead: { minWidth: size.leadColumn },
  body: { flex: 1 },
});

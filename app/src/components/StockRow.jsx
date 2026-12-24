import { useRef } from 'react';
import { StyleSheet, View } from 'react-native';
import { Pressable } from 'react-native-gesture-handler';
import ReanimatedSwipeable from 'react-native-gesture-handler/ReanimatedSwipeable';

import { colors, size, space, urgentDays } from '../theme';
import { formatDDay } from '../utils/date';
import Txt from './Txt';

// Why: 내 종목 한 줄. 누르면 종목 상세, 왼쪽으로 밀면 삭제 버튼이 나온다
// Why: Pressable을 gesture-handler 것으로 써야 미는 동작이 누르기로 잘못 처리되지 않는다
export default function StockRow({ stock, deadline, onPress, onDelete }) {
  const swipeable = useRef(null);
  const open = useRef(false);

  const onRowPress = () => {
    // Why: 삭제 버튼이 열려 있을 때 줄을 누르면 이동하지 않고 닫기만 한다
    if (open.current) swipeable.current?.close();
    else onPress();
  };

  const renderDelete = () => (
    <Pressable style={styles.delete} onPress={onDelete} accessibilityRole="button">
      <Txt variant="bodyStrong" tone="bg">
        삭제
      </Txt>
    </Pressable>
  );

  return (
    <View style={styles.separator}>
      <ReanimatedSwipeable
        ref={swipeable}
        renderRightActions={renderDelete}
        overshootRight={false}
        onSwipeableWillOpen={() => {
          open.current = true;
        }}
        onSwipeableWillClose={() => {
          open.current = false;
        }}
      >
        <Pressable
          style={({ pressed }) => [styles.row, pressed && styles.pressed]}
          onPress={onRowPress}
          accessibilityRole="button"
          // Why: 화면 읽기 기능을 쓰면 밀 수 없어서 삭제를 동작 메뉴로도 제공한다
          accessibilityActions={[{ name: 'delete', label: '삭제' }]}
          onAccessibilityAction={(e) => e.nativeEvent.actionName === 'delete' && onDelete()}
        >
          <View style={styles.name}>
            <Txt variant="bodyStrong">{stock.corpName}</Txt>
            <Txt variant="caption" tone="sub" num>
              {stock.stockCode}
            </Txt>
          </View>
          {deadline ? (
            <Txt variant="caption" tone={deadline.days <= urgentDays ? 'accent' : 'sub'} num>
              {`${deadline.kind} · ${formatDDay(deadline.days)}`}
            </Txt>
          ) : null}
        </Pressable>
      </ReanimatedSwipeable>
    </View>
  );
}

const styles = StyleSheet.create({
  separator: { borderBottomWidth: StyleSheet.hairlineWidth, borderBottomColor: colors.line },
  // Why: 바탕이 흰색이어야 닫혀 있을 때 뒤의 삭제 버튼이 비치지 않는다
  row: { paddingVertical: space.lg, backgroundColor: colors.bg },
  pressed: { backgroundColor: colors.pressed },
  name: { flexDirection: 'row', alignItems: 'baseline', gap: space.sm },
  delete: { width: size.swipeAction, alignItems: 'center', justifyContent: 'center', backgroundColor: colors.text },
});

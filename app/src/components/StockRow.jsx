import { Pressable, StyleSheet, View } from 'react-native';
import ReanimatedSwipeable from 'react-native-gesture-handler/ReanimatedSwipeable';

import { colors, size, space, urgentDays } from '../theme';
import { formatDDay } from '../utils/date';
import Txt from './Txt';

// Why: 내 종목 한 줄. 왼쪽으로 밀면 삭제 버튼이 나온다
export default function StockRow({ stock, deadline, onDelete }) {
  const renderDelete = () => (
    <Pressable style={styles.delete} onPress={onDelete} accessibilityRole="button">
      <Txt variant="bodyStrong" tone="bg">
        삭제
      </Txt>
    </Pressable>
  );

  return (
    <View style={styles.separator}>
      <ReanimatedSwipeable renderRightActions={renderDelete} overshootRight={false}>
        <View
          style={styles.row}
          accessible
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
        </View>
      </ReanimatedSwipeable>
    </View>
  );
}

const styles = StyleSheet.create({
  separator: { borderBottomWidth: StyleSheet.hairlineWidth, borderBottomColor: colors.line },
  // Why: 바탕이 흰색이어야 닫혀 있을 때 뒤의 삭제 버튼이 비치지 않는다
  row: { paddingVertical: space.lg, backgroundColor: colors.bg },
  name: { flexDirection: 'row', alignItems: 'baseline', gap: space.sm },
  delete: { width: size.swipeAction, alignItems: 'center', justifyContent: 'center', backgroundColor: colors.text },
});

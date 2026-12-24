import { StyleSheet, View } from 'react-native';

import { size, space } from '../theme';
import IconButton from './IconButton';
import Txt from './Txt';

// Why: 기본 내비게이션 헤더 대신 화면 안에서 제목을 그려 신문처럼 담백하게 보이게 한다
// Why: onBack을 주면 뒤로 가기, right를 주면 오른쪽 버튼이 붙는다. 쌓이는 화면들이 같이 쓴다
export default function Header({ title, caption, onBack, right }) {
  return (
    <View style={styles.header}>
      {caption ? (
        <Txt variant="caption" tone="sub" num>
          {caption}
        </Txt>
      ) : null}
      <View style={styles.row}>
        {onBack ? (
          <View style={styles.back}>
            <IconButton name="arrow-left" label="뒤로 가기" onPress={onBack} />
          </View>
        ) : null}
        <Txt variant="heading" accessibilityRole="header" style={styles.title}>
          {title}
        </Txt>
        {right}
      </View>
    </View>
  );
}

const styles = StyleSheet.create({
  header: { paddingVertical: space.lg },
  // Why: 버튼이 있든 없든 제목 줄 높이를 48로 맞춰 화면마다 제목 위치가 같게 한다
  row: { flexDirection: 'row', alignItems: 'center', minHeight: size.touch },
  // Why: 48 영역 안의 아이콘이 화면 왼쪽 여백선에 맞아 보이게 당긴다
  back: { marginLeft: -space.md },
  title: { flex: 1 },
});

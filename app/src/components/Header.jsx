import { StyleSheet, View } from 'react-native';

import { space } from '../theme';
import Txt from './Txt';

// Why: 기본 내비게이션 헤더 대신 화면 안에서 제목을 그려 신문처럼 담백하게 보이게 한다
export default function Header({ title, caption }) {
  return (
    <View style={styles.header}>
      {caption ? (
        <Txt variant="caption" tone="sub" num>
          {caption}
        </Txt>
      ) : null}
      <Txt variant="heading" accessibilityRole="header">
        {title}
      </Txt>
    </View>
  );
}

const styles = StyleSheet.create({
  header: { paddingVertical: space.lg },
});

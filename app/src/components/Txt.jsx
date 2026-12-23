import { StyleSheet, Text } from 'react-native';

import { colors, text } from '../theme';

// Why: 모든 글자가 이 컴포넌트를 거치면 글꼴과 크기가 화면마다 어긋나지 않는다
export default function Txt({ variant = 'body', tone = 'text', num = false, style, ...rest }) {
  return (
    <Text
      // Why: num은 날짜·숫자의 자릿수 폭을 똑같이 맞춰 세로로 가지런하게 보이게 한다
      style={[text[variant], { color: colors[tone] }, num && styles.num, style]}
      {...rest}
    />
  );
}

const styles = StyleSheet.create({
  num: { fontVariant: ['tabular-nums'] },
});

import { Pressable, StyleSheet } from 'react-native';

import { size } from '../theme';
import Txt from './Txt';

// Why: "다시 시도"처럼 글자만 있는 버튼도 누르는 영역은 48이어야 한다
export default function TextButton({ label, onPress }) {
  return (
    <Pressable style={styles.button} onPress={onPress} accessibilityRole="button">
      <Txt variant="bodyStrong">{label}</Txt>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: { minHeight: size.touch, minWidth: size.touch, alignSelf: 'flex-start', justifyContent: 'center' },
});

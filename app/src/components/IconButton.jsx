import Feather from '@expo/vector-icons/Feather';
import { Pressable, StyleSheet } from 'react-native';

import { colors, size } from '../theme';

// Why: 아이콘만 있는 버튼은 누르는 영역(48)과 읽어 주는 이름이 빠지기 쉬워 한 곳에서 만든다
export default function IconButton({ name, label, onPress }) {
  return (
    <Pressable style={styles.button} onPress={onPress} accessibilityRole="button" accessibilityLabel={label}>
      <Feather name={name} size={size.icon} color={colors.text} />
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: { width: size.touch, height: size.touch, alignItems: 'center', justifyContent: 'center' },
});

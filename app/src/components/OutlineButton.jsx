import Feather from '@expo/vector-icons/Feather';
import { Pressable, StyleSheet } from 'react-native';

import { colors, radius, size, space } from '../theme';
import Txt from './Txt';

// Why: 색을 채우지 않고 가는 테두리만 두는 버튼. 내 종목과 공시 상세가 같이 쓴다
export default function OutlineButton({ label, icon, onPress, style }) {
  return (
    <Pressable
      style={({ pressed }) => [styles.button, pressed && styles.pressed, style]}
      onPress={onPress}
      accessibilityRole="button"
    >
      {icon ? <Feather name={icon} size={size.icon} color={colors.text} /> : null}
      <Txt variant="bodyStrong">{label}</Txt>
    </Pressable>
  );
}

const styles = StyleSheet.create({
  button: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    gap: space.sm,
    minHeight: size.touch,
    paddingHorizontal: space.lg,
    borderWidth: size.border,
    borderColor: colors.text,
    borderRadius: radius.input,
  },
  pressed: { backgroundColor: colors.pressed },
});

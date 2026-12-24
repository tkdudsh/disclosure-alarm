import { Pressable, StyleSheet, View } from 'react-native';

import { size, space } from '../theme';
import Txt from './Txt';

const OPTIONS = [
  { all: false, label: '중요만' },
  { all: true, label: '전체' },
];

export default function FilterToggle({ all, onChange }) {
  return (
    <View style={styles.row}>
      {OPTIONS.map((option, index) => {
        const selected = option.all === all;
        return (
          <View key={option.label} style={styles.row}>
            {index > 0 ? (
              <Txt variant="caption" tone="sub">
                |
              </Txt>
            ) : null}
            <Pressable
              style={styles.button}
              onPress={() => onChange(option.all)}
              accessibilityRole="button"
              accessibilityState={{ selected }}
            >
              <Txt variant={selected ? 'captionStrong' : 'caption'} tone={selected ? 'text' : 'sub'}>
                {option.label}
              </Txt>
            </Pressable>
          </View>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  row: { flexDirection: 'row', alignItems: 'center', gap: space.xs },
  button: { minWidth: size.touch, minHeight: size.touch, alignItems: 'center', justifyContent: 'center' },
});

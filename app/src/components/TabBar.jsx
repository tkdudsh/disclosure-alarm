import Feather from '@expo/vector-icons/Feather';
import { Pressable, StyleSheet, View } from 'react-native';
import { useSafeAreaInsets } from 'react-native-safe-area-context';

import { colors, size, space } from '../theme';
import Txt from './Txt';

// Why: 탭 이름(route.name)마다 어떤 아이콘을 쓸지 여기서만 정한다
const ICONS = {
  Home: 'home',
  MyStocks: 'bookmark',
  Settings: 'settings',
};

export default function TabBar({ state, descriptors, navigation }) {
  const insets = useSafeAreaInsets();

  return (
    // Why: 아래 안전 영역만큼 띄워서 홈 막대에 글자가 가리지 않게 한다
    <View style={[styles.bar, { paddingBottom: insets.bottom }]}>
      {state.routes.map((route, index) => {
        const selected = state.index === index;
        const label = descriptors[route.key].options.title;
        const color = selected ? colors.text : colors.sub;

        const onPress = () => {
          // Why: 직접 만든 탭 바도 tabPress를 알려야 나중에 "다시 누르면 맨 위로" 같은 기능이 동작한다
          const event = navigation.emit({ type: 'tabPress', target: route.key, canPreventDefault: true });
          if (!selected && !event.defaultPrevented) {
            navigation.navigate(route.name, route.params);
          }
        };

        return (
          <Pressable
            key={route.key}
            style={styles.item}
            onPress={onPress}
            accessibilityRole="tab"
            accessibilityState={{ selected }}
            accessibilityLabel={label}
          >
            <Feather name={ICONS[route.name]} size={size.tabIcon} color={color} />
            {/* Why: 감싼 View의 폭이 글자 폭이라, 안의 밑줄이 저절로 글자 길이가 된다 */}
            <View style={styles.label}>
              <Txt variant={selected ? 'captionStrong' : 'caption'} tone={selected ? 'text' : 'sub'}>
                {label}
              </Txt>
              {/* Why: 안 고른 탭에도 투명한 밑줄을 둬서 탭을 바꿔도 글자 높이가 흔들리지 않는다 */}
              <View style={[styles.underline, selected && styles.underlineSelected]} />
            </View>
          </Pressable>
        );
      })}
    </View>
  );
}

const styles = StyleSheet.create({
  bar: {
    flexDirection: 'row',
    backgroundColor: colors.bg,
    borderTopWidth: StyleSheet.hairlineWidth,
    borderTopColor: colors.line,
  },
  // Why: height 대신 minHeight를 써서 휴대폰 글자 크기를 키워도 글자가 잘리지 않게 한다
  item: { flex: 1, minHeight: size.tabBar, alignItems: 'center', justifyContent: 'center' },
  label: { alignItems: 'center', marginTop: space.xs },
  underline: { alignSelf: 'stretch', height: size.tabUnderline, backgroundColor: 'transparent' },
  underlineSelected: { backgroundColor: colors.text },
});

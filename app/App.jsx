import { DefaultTheme, NavigationContainer } from '@react-navigation/native';
import { useFonts } from 'expo-font';
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider } from 'react-native-safe-area-context';

import RootNavigator from './src/navigation/RootNavigator';
import { colors, fonts } from './src/theme';

// Why: 화면 전환 중에도 회색이 비치지 않게 내비게이션 바탕을 흰색으로 둔다
const navigationTheme = {
  ...DefaultTheme,
  colors: { ...DefaultTheme.colors, background: colors.bg },
};

export default function App() {
  const [loaded, error] = useFonts({
    [fonts.regular]: require('./assets/fonts/Pretendard-Regular.otf'),
    [fonts.medium]: require('./assets/fonts/Pretendard-Medium.otf'),
    [fonts.bold]: require('./assets/fonts/Pretendard-Bold.otf'),
  });

  // Why: 로드 전에 그리면 기본 글꼴이 잠깐 보인다. 로드에 실패하면 빈 화면에 갇히지 않게 그냥 그린다
  if (!loaded && !error) return null;

  return (
    <SafeAreaProvider>
      <NavigationContainer theme={navigationTheme}>
        <RootNavigator />
      </NavigationContainer>
      <StatusBar style="dark" />
    </SafeAreaProvider>
  );
}

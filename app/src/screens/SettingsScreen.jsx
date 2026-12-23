import Header from '../components/Header';
import Screen from '../components/Screen';
import Txt from '../components/Txt';

// Why: 탭 이동을 먼저 확인하려는 빈 화면이다
export default function SettingsScreen() {
  return (
    <Screen>
      <Header title="설정" />
      <Txt tone="sub">3-6에서 만들어요</Txt>
    </Screen>
  );
}

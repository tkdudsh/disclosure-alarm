import Header from '../components/Header';
import Screen from '../components/Screen';
import Txt from '../components/Txt';

// Why: 탭 이동을 먼저 확인하려는 빈 화면이다
export default function MyStocksScreen() {
  return (
    <Screen>
      <Header title="내 종목" />
      <Txt tone="sub">3-2에서 만들어요</Txt>
    </Screen>
  );
}

import { useState } from 'react';
import { RefreshControl, StyleSheet, View } from 'react-native';

import DeadlineSection from '../components/DeadlineSection';
import FeaturedSection from '../components/FeaturedSection';
import Header from '../components/Header';
import Screen from '../components/Screen';
import Welcome from '../components/Welcome';
import { useDeadlineAlerts } from '../hooks/useDeadlineAlerts';
import { useFeaturedDisclosures } from '../hooks/useFeaturedDisclosures';
import { useMyStocks } from '../store/MyStocksContext';
import { colors, space, urgentDays } from '../theme';
import { formatKoreanDate } from '../utils/date';
import { upcomingDeadlines } from '../utils/deadline';

const UPCOMING_DAYS = 14;

export default function HomeScreen({ navigation }) {
  const { stocks, loaded } = useMyStocks();

  // Why: 다 읽기 전에 그리면 처음 안내가 잠깐 보였다가 바뀌어 깜빡인다
  if (!loaded) return null;
  if (stocks.length === 0) return <Welcome onStart={() => navigation.navigate('AddStock')} />;
  return <HomeContent stocks={stocks} navigation={navigation} />;
}

// Why: 종목이 있을 때만 만들어지므로, 처음 안내를 보는 동안에는 서버를 부르지 않는다
function HomeContent({ stocks, navigation }) {
  const openDisclosure = (rceptNo) => navigation.navigate('DisclosureDetail', { rceptNo });
  const codes = stocks.map((s) => s.stockCode).join(',');
  const deadlines = useDeadlineAlerts(codes);
  const featured = useFeaturedDisclosures();
  const [refreshing, setRefreshing] = useState(false);

  // Why: 방금 지운 종목의 줄이 새 응답이 올 때까지 남지 않게 지금 내 종목으로 한 번 거른다
  const mine = new Set(stocks.map((s) => s.stockCode));
  const items = deadlines.alerts
    ? upcomingDeadlines(deadlines.alerts, UPCOMING_DAYS).filter((a) => mine.has(a.stockCode))
    : null;

  // Why: 받지 못한 상태에서 "할 일 없음"이라고 하면 사실이 아닐 수 있어 개수를 빼고 보여 준다
  const urgent = items?.filter((a) => a.days <= urgentDays).length;
  let title = '이번 주 할 일';
  if (urgent !== undefined) title = urgent > 0 ? `이번 주 할 일 ${urgent}개` : '이번 주 할 일 없음';

  const onRefresh = async () => {
    setRefreshing(true);
    // Why: 두 요청을 동시에 보낸다. 각자 오류를 처리하므로 하나가 실패해도 다른 쪽은 갱신된다
    await Promise.all([deadlines.reload(), featured.reload()]);
    setRefreshing(false);
  };

  return (
    <Screen
      refreshControl={
        <RefreshControl refreshing={refreshing} onRefresh={onRefresh} colors={[colors.text]} tintColor={colors.text} />
      }
    >
      <Header caption={formatKoreanDate()} title={title} />
      <DeadlineSection
        items={items}
        error={deadlines.error}
        withinDays={UPCOMING_DAYS}
        onPressItem={openDisclosure}
      />
      <View style={styles.next}>
        <FeaturedSection {...featured} onMore={featured.loadMore} onPressItem={openDisclosure} />
      </View>
    </Screen>
  );
}

const styles = StyleSheet.create({
  next: { marginTop: space.section },
});

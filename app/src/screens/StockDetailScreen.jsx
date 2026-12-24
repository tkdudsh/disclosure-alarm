import { useCallback, useState } from 'react';
import { RefreshControl, StyleSheet, View } from 'react-native';

import { getJson } from '../api/client';
import DeadlineRow from '../components/DeadlineRow';
import FilterToggle from '../components/FilterToggle';
import Header from '../components/Header';
import ListRow from '../components/ListRow';
import Screen from '../components/Screen';
import SectionHeader from '../components/SectionHeader';
import StatusLine from '../components/StatusLine';
import Txt from '../components/Txt';
import { useRequest } from '../hooks/useRequest';
import { colors, space } from '../theme';
import { formatMonthDay } from '../utils/date';
import { upcomingDeadlines } from '../utils/deadline';

export default function StockDetailScreen({ route, navigation }) {
  const { stockCode, corpName } = route.params;
  const [all, setAll] = useState(false);
  const [refreshing, setRefreshing] = useState(false);

  const deadlines = useRequest(useCallback(() => getJson(`/api/alerts?stockCodes=${stockCode}`), [stockCode]));
  const disclosures = useRequest(
    useCallback(() => getJson(`/api/companies/${stockCode}/disclosures?all=${all}`), [stockCode, all]),
  );

  // Why: 종목 하나의 화면이라 14일 제한 없이 앞으로의 마감을 모두 보여 준다
  const upcoming = deadlines.data ? upcomingDeadlines(deadlines.data, Infinity) : [];
  const openDisclosure = (rceptNo) => navigation.navigate('DisclosureDetail', { rceptNo });

  const onRefresh = async () => {
    setRefreshing(true);
    await Promise.all([deadlines.reload(), disclosures.reload()]);
    setRefreshing(false);
  };

  const errorText =
    disclosures.error?.code === 'HTTP_404' ? '없는 종목이에요' : disclosures.error?.message;

  return (
    <Screen
      bottomInset
      refreshControl={
        <RefreshControl refreshing={refreshing} onRefresh={onRefresh} colors={[colors.text]} tintColor={colors.text} />
      }
    >
      <Header caption={stockCode} title={corpName} onBack={() => navigation.goBack()} />

      {/* Why: 마감이 없으면 섹션을 통째로 숨긴다. 못 불러온 것은 "없음"과 달라서 오류를 보여 준다 */}
      {upcoming.length > 0 || deadlines.error ? (
        <View style={styles.section}>
          <SectionHeader title="진행 중인 마감" />
          {deadlines.error ? <StatusLine text={deadlines.error.message} /> : null}
          {upcoming.map((item) => (
            <DeadlineRow key={item.rceptNo} item={item} onPress={() => openDisclosure(item.rceptNo)} />
          ))}
        </View>
      ) : null}

      <SectionHeader title="공시" right={<FilterToggle all={all} onChange={setAll} />} />
      {errorText ? <StatusLine text={errorText} /> : null}
      {!errorText && !disclosures.data ? <StatusLine text="불러오는 중…" /> : null}
      {disclosures.data?.length === 0 ? <StatusLine text="최근 90일 공시가 없어요" /> : null}
      {disclosures.data?.map((item) => (
        <ListRow
          key={item.rceptNo}
          onPress={() => openDisclosure(item.rceptNo)}
          lead={
            <Txt variant="caption" tone="sub" num>
              {formatMonthDay(item.rceptDate)}
            </Txt>
          }
        >
          <Txt numberOfLines={2} tone={item.grade === 'NOISE' ? 'sub' : 'text'}>
            {item.reportName}
          </Txt>
        </ListRow>
      ))}
    </Screen>
  );
}

const styles = StyleSheet.create({
  section: { marginBottom: space.section },
});

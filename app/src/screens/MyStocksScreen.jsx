import { useFocusEffect } from '@react-navigation/native';
import { useCallback, useState } from 'react';
import { Pressable, StyleSheet, View } from 'react-native';

import { getJson } from '../api/client';
import Header from '../components/Header';
import IconButton from '../components/IconButton';
import Screen from '../components/Screen';
import StockRow from '../components/StockRow';
import Txt from '../components/Txt';
import { useMyStocks } from '../store/MyStocksContext';
import { colors, radius, size, space } from '../theme';
import { nearestDeadlines } from '../utils/deadline';

export default function MyStocksScreen({ navigation }) {
  const { stocks, loaded, remove } = useMyStocks();
  const [deadlines, setDeadlines] = useState({});
  const [notice, setNotice] = useState('');
  // Why: 배열은 내용이 같아도 새것으로 보일 수 있어, 글자 하나로 바꿔 "종목이 바뀌었는지"를 판단한다
  const codes = stocks.map((s) => s.stockCode).join(',');

  // Why: 이 탭으로 돌아올 때마다 마감 정보를 새로 받는다
  useFocusEffect(
    useCallback(() => {
      if (!codes) return undefined;
      let active = true;

      async function load() {
        try {
          // Why: 종목마다 부르지 않고 내 종목 전체를 한 번에 묻는다
          const alerts = await getJson(`/api/alerts?stockCodes=${codes}`);
          if (active) setDeadlines(nearestDeadlines(alerts));
        } catch {
          if (active) setDeadlines({}); // Why: 마감을 못 받아도 목록은 그대로 보여 준다
        }
      }

      load();
      return () => {
        active = false;
      };
    }, [codes]),
  );

  const onDelete = async (code) => {
    const result = await remove(code);
    setNotice(result.ok ? '' : '저장하지 못했어요. 앱을 다시 켜면 되돌아올 수 있어요');
  };

  const openAdd = () => navigation.navigate('AddStock');

  return (
    <Screen>
      <Header title="내 종목" right={<IconButton name="plus" label="종목 추가" onPress={openAdd} />} />
      {notice ? <Txt tone="sub">{notice}</Txt> : null}

      {/* Why: 다 읽기 전에는 "없어요"가 잠깐 보이지 않게 아무것도 그리지 않는다 */}
      {loaded && stocks.length === 0 ? (
        <View style={styles.empty}>
          <Txt tone="sub">아직 추가한 종목이 없어요</Txt>
          <Pressable style={styles.button} onPress={openAdd} accessibilityRole="button">
            <Txt variant="bodyStrong">종목 추가</Txt>
          </Pressable>
        </View>
      ) : null}

      {stocks.map((stock) => (
        <StockRow
          key={stock.stockCode}
          stock={stock}
          deadline={deadlines[stock.stockCode]}
          onDelete={() => onDelete(stock.stockCode)}
        />
      ))}
    </Screen>
  );
}

const styles = StyleSheet.create({
  empty: { alignItems: 'center', gap: space.lg, paddingVertical: space.section },
  // Why: 색을 채우지 않고 가는 테두리만 둔다
  button: {
    minHeight: size.touch,
    justifyContent: 'center',
    paddingHorizontal: space.lg,
    borderWidth: size.border,
    borderColor: colors.text,
    borderRadius: radius.input,
  },
});

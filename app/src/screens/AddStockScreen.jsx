import Feather from '@expo/vector-icons/Feather';
import { useEffect, useRef, useState } from 'react';
import { Pressable, StyleSheet, TextInput, View } from 'react-native';

import { getJson } from '../api/client';
import Header from '../components/Header';
import Screen from '../components/Screen';
import Txt from '../components/Txt';
import { useMyStocks } from '../store/MyStocksContext';
import { MAX_STOCKS } from '../store/myStocks';
import { colors, radius, size, space, text, timing } from '../theme';

const NOTICES = {
  LIMIT: `종목은 ${MAX_STOCKS}개까지 추가할 수 있어요`,
  SAVE_FAILED: '저장하지 못했어요. 앱을 끄면 사라질 수 있어요',
};

const EMPTY = { results: [], message: '' };

export default function AddStockScreen({ navigation }) {
  const { has, add } = useMyStocks();
  const inputRef = useRef(null);
  const [query, setQuery] = useState('');
  const [search, setSearch] = useState(EMPTY);
  const [notice, setNotice] = useState('');

  // Why: 화면이 밀려 들어오는 도중의 autoFocus는 안드로이드에서 키보드가 안 뜰 수 있어, 전환이 끝난 뒤 초점을 준다
  useEffect(
    () =>
      navigation.addListener('transitionEnd', (e) => {
        if (!e.data.closing) inputRef.current?.focus();
      }),
    [navigation],
  );

  useEffect(() => {
    const q = query.trim();
    setNotice('');
    if (!q) {
      setSearch(EMPTY);
      return undefined;
    }

    // Why: 글자가 바뀌면 이 값이 false가 되어, 늦게 도착한 이전 검색 결과는 버려진다
    let active = true;
    setSearch((prev) => ({ results: prev.results, message: '검색 중' }));

    // Why: 입력을 멈춘 뒤에만 검색해서 글자마다 서버를 부르지 않는다
    const timer = setTimeout(async () => {
      try {
        const results = await getJson(`/api/companies?q=${encodeURIComponent(q)}`);
        if (active) setSearch({ results, message: results.length ? '' : '검색 결과가 없어요' });
      } catch (error) {
        if (active) setSearch({ results: [], message: error.message });
      }
    }, timing.searchDebounce);

    return () => {
      active = false;
      clearTimeout(timer);
    };
  }, [query]);

  const onAdd = async (company) => {
    const result = await add(company);
    setNotice(NOTICES[result.reason] ?? '');
  };

  const status = notice || search.message;

  return (
    // Why: 스크롤하면 키보드가 내려가고, 키보드가 떠 있어도 결과 줄은 한 번에 눌린다
    <Screen keyboardDismissMode="on-drag" keyboardShouldPersistTaps="handled">
      <Header title="종목 추가" onBack={() => navigation.goBack()} />
      {/* Why: 입력칸은 Txt로 만들 수 없어 TextInput을 쓰고, 글꼴과 크기는 theme에서 가져온다 */}
      <TextInput
        ref={inputRef}
        style={styles.input}
        value={query}
        onChangeText={setQuery}
        placeholder="회사 이름 또는 종목코드"
        placeholderTextColor={colors.sub}
        selectionColor={colors.text}
        autoCorrect={false}
        returnKeyType="search"
        accessibilityLabel="종목 검색"
      />
      {status ? (
        <Txt variant="caption" tone="sub" style={styles.status}>
          {status}
        </Txt>
      ) : null}

      {search.results.map((company) => {
        const added = has(company.stockCode);
        return (
          <Pressable
            key={company.stockCode}
            style={styles.row}
            disabled={added}
            onPress={() => onAdd(company)}
            accessibilityRole="button"
            accessibilityState={{ disabled: added }}
          >
            <View style={styles.name}>
              <Txt variant="bodyStrong">{company.corpName}</Txt>
              <Txt variant="caption" tone="sub" num>
                {company.stockCode}
              </Txt>
            </View>
            {added ? (
              <Txt variant="caption" tone="sub">
                추가됨
              </Txt>
            ) : (
              <Feather name="plus" size={size.icon} color={colors.text} />
            )}
          </Pressable>
        );
      })}
    </Screen>
  );
}

const styles = StyleSheet.create({
  // Why: lineHeight는 안드로이드 입력칸에서 글자가 잘릴 수 있어 글꼴과 크기만 가져온다
  input: {
    minHeight: size.touch,
    paddingHorizontal: space.md,
    borderWidth: size.border,
    borderColor: colors.line,
    borderRadius: radius.input,
    fontFamily: text.body.fontFamily,
    fontSize: text.body.fontSize,
    color: colors.text,
  },
  status: { paddingTop: space.sm },
  row: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: space.md,
    minHeight: size.touch,
    paddingVertical: space.lg,
    borderBottomWidth: StyleSheet.hairlineWidth,
    borderBottomColor: colors.line,
  },
  name: { flex: 1, flexDirection: 'row', flexWrap: 'wrap', alignItems: 'baseline', columnGap: space.sm },
});

import AsyncStorage from '@react-native-async-storage/async-storage';
import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';

import { addStock, parseStocks, removeStock } from './myStocks';

const STORAGE_KEY = 'myStocks:v1'; // Why: 저장 모양이 바뀌면 v2로 올려 옛 값과 구분한다

const MyStocksContext = createContext(null);

export function MyStocksProvider({ children }) {
  const [stocks, setStocks] = useState([]);
  const [loaded, setLoaded] = useState(false);
  // Why: 연달아 빠르게 눌러도 항상 가장 최근 목록을 기준으로 계산하려고 ref에도 둔다
  const stocksRef = useRef([]);
  // Why: 읽기에 실패했는데 저장하면 폰에 남아 있던 목록을 덮어써 버린다
  const canSaveRef = useRef(true);

  useEffect(() => {
    async function load() {
      try {
        const saved = parseStocks(await AsyncStorage.getItem(STORAGE_KEY));
        stocksRef.current = saved;
        setStocks(saved);
      } catch (error) {
        canSaveRef.current = false;
        console.warn('내 종목을 읽지 못했어요', error);
      }
      setLoaded(true);
    }
    load();
  }, []);

  // Why: 화면을 먼저 바꾸고 저장한다. 저장에 실패해도 앱은 계속 동작하고 결과만 알려 준다
  const commit = useCallback(async (next) => {
    stocksRef.current = next;
    setStocks(next);
    if (!canSaveRef.current) return { ok: false, reason: 'SAVE_FAILED' };
    try {
      await AsyncStorage.setItem(STORAGE_KEY, JSON.stringify(next));
      return { ok: true };
    } catch (error) {
      console.warn('내 종목을 저장하지 못했어요', error);
      return { ok: false, reason: 'SAVE_FAILED' };
    }
  }, []);

  const add = useCallback(
    async (company) => {
      // Why: 다 읽기 전에 추가하면 저장된 목록이 새 종목 하나로 덮인다
      if (!loaded) return { ok: false, reason: 'NOT_LOADED' };
      const result = addStock(stocksRef.current, company, Date.now());
      if (result.reason) return { ok: false, reason: result.reason };
      return commit(result.stocks);
    },
    [loaded, commit],
  );

  const remove = useCallback((code) => commit(removeStock(stocksRef.current, code)), [commit]);

  const value = useMemo(
    () => ({
      stocks,
      loaded,
      has: (code) => stocks.some((s) => s.stockCode === code),
      add,
      remove,
    }),
    [stocks, loaded, add, remove],
  );

  return <MyStocksContext.Provider value={value}>{children}</MyStocksContext.Provider>;
}

export function useMyStocks() {
  const context = useContext(MyStocksContext);
  // Why: Provider를 빠뜨리면 바로 알 수 있게 한다
  if (!context) throw new Error('MyStocksProvider 안에서만 쓸 수 있어요');
  return context;
}

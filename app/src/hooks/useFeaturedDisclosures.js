import { useCallback, useEffect, useRef, useState } from 'react';

import { getJson } from '../api/client';
import { appendUnique } from '../utils/list';

const PAGE_SIZE = 5;

const fetchPage = (page) => getJson(`/api/disclosures/featured?page=${page}&size=${PAGE_SIZE}`);

// Why: items가 null이고 error가 비어 있으면 "처음 불러오는 중"이다
const INITIAL = { items: null, page: 0, hasNext: false, error: '', moreError: '' };

export function useFeaturedDisclosures() {
  const [state, setState] = useState(INITIAL);
  const [loadingMore, setLoadingMore] = useState(false);
  // Why: 새로고침하면 번호를 올려, 그 전에 보낸 "더 보기" 응답을 버린다
  const generation = useRef(0);
  // Why: state는 다음에 그릴 때 바뀌므로, 빠르게 두 번 누르는 것은 ref로 바로 막는다
  const busy = useRef(false);

  const reload = useCallback(async () => {
    const id = ++generation.current;
    busy.current = true; // Why: 처음부터 다시 받는 동안 "더 보기"가 옛 페이지 번호로 나가지 않게 한다
    setLoadingMore(false);
    try {
      const data = await fetchPage(0);
      if (id === generation.current) setState({ ...INITIAL, items: data.items, hasNext: data.hasNext });
    } catch (error) {
      if (id === generation.current) setState({ ...INITIAL, error: error.message });
    }
    if (id === generation.current) busy.current = false;
  }, []);

  useEffect(() => {
    reload();
  }, [reload]);

  const loadMore = async () => {
    if (busy.current || !state.hasNext) return;
    busy.current = true;
    setLoadingMore(true);
    const id = generation.current;
    try {
      const page = state.page + 1;
      const data = await fetchPage(page);
      if (id !== generation.current) return;
      setState((prev) => ({
        ...prev,
        items: appendUnique(prev.items, data.items),
        page,
        hasNext: data.hasNext,
        moreError: '',
      }));
    } catch (error) {
      // Why: 더 보기가 실패해도 이미 받은 목록은 남기고 다시 누를 수 있게 한다
      if (id !== generation.current) return;
      setState((prev) => ({ ...prev, moreError: error.message }));
    }
    busy.current = false;
    setLoadingMore(false);
  };

  return { ...state, loadingMore, reload, loadMore };
}

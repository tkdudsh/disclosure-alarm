import { useCallback, useEffect, useRef, useState } from 'react';

const EMPTY = { request: null, data: null, error: null };

// Why: "불러오기, 오류, 다시 시도, 늦은 응답 버리기"를 화면마다 다시 쓰지 않는다
// request는 useCallback으로 감싼 함수여야 한다. 바뀌면 처음부터 다시 부른다
export function useRequest(request) {
  const [state, setState] = useState(EMPTY);
  const latest = useRef(0);

  const reload = useCallback(async () => {
    const id = ++latest.current;
    try {
      const data = await request();
      if (id === latest.current) setState({ request, data, error: null });
    } catch (error) {
      if (id === latest.current) setState({ request, data: null, error });
    }
  }, [request]);

  useEffect(() => {
    reload();
  }, [reload]);

  // Why: 다시 시도할 때는 오류 문구를 지우고 "불러오는 중"부터 보여 준다
  const retry = () => {
    setState(EMPTY);
    reload();
  };

  // Why: 조건(중요만/전체)을 바꾼 직후에는 이전 조건의 결과를 보여 주지 않는다
  const current = state.request === request;
  return { data: current ? state.data : null, error: current ? state.error : null, reload, retry };
}

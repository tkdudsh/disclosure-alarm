import { useFocusEffect } from '@react-navigation/native';
import { useCallback, useRef, useState } from 'react';

import { getJson } from '../api/client';

// Why: 불러오기 규칙을 화면에서 떼어 두면 화면은 그리기만 하면 된다
export function useDeadlineAlerts(codes) {
  // Why: alerts가 null이고 error가 비어 있으면 "처음 불러오는 중"이다
  const [state, setState] = useState({ alerts: null, error: '' });
  // Why: 요청마다 번호를 매겨, 늦게 도착한 이전 응답이 새 결과를 덮어쓰지 않게 한다
  const latest = useRef(0);

  const reload = useCallback(async () => {
    const id = ++latest.current;
    try {
      const alerts = await getJson(`/api/alerts?stockCodes=${codes}`);
      if (id === latest.current) setState({ alerts, error: '' });
    } catch (error) {
      if (id === latest.current) setState({ alerts: null, error: error.message });
    }
  }, [codes]);

  // Why: 홈 탭으로 돌아올 때마다 다시 부른다. 그 사이 내 종목이 바뀌었을 수 있다
  useFocusEffect(
    useCallback(() => {
      reload();
    }, [reload]),
  );

  return { ...state, reload };
}

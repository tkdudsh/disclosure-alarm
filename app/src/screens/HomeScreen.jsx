import { useEffect, useState } from 'react';

import { getJson } from '../api/client';
import Header from '../components/Header';
import Screen from '../components/Screen';
import Txt from '../components/Txt';
import { formatKoreanDate } from '../utils/date';

// Why: 3-1에서는 서버 연결만 확인한다. 3-3에서 진짜 홈으로 바꾼다
export default function HomeScreen() {
  const [status, setStatus] = useState('서버 확인 중');

  useEffect(() => {
    let active = true; // Why: 화면이 사라진 뒤에 도착한 응답은 버린다

    async function check() {
      try {
        // Why: 주소에 한글을 넣을 때는 encodeURIComponent로 바꿔야 안전하다
        const companies = await getJson(`/api/companies?q=${encodeURIComponent('코윈')}`);
        if (active) setStatus(`서버 연결됨 · 검색 결과 ${companies.length}개`);
      } catch (error) {
        if (active) setStatus(`연결 실패 · ${error.message}`);
      }
    }

    check();
    return () => {
      active = false;
    };
  }, []); // Why: 빈 배열이면 화면이 처음 나타날 때 한 번만 실행한다

  return (
    <Screen>
      <Header caption={formatKoreanDate()} title="홈" />
      <Txt tone="sub" num>
        {status}
      </Txt>
    </Screen>
  );
}

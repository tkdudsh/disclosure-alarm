import { dDay } from './date';

// Why: /api/alerts 결과에서 종목마다 "오늘 이후 가장 빠른 마감" 하나만 고른다
export function nearestDeadlines(alerts, today = new Date()) {
  const nearest = {};
  for (const alert of alerts) {
    if (!alert.deadline) continue;
    const days = dDay(alert.deadline, today);
    if (days < 0) continue; // Why: 지난 마감은 할 수 있는 일이 없다

    const current = nearest[alert.stockCode];
    if (!current || days < current.days) {
      // Why: 제목은 "회사 · 종류" 모양이다. 회사 이름은 이미 줄 위에 있어서 종류만 쓴다
      const kind = alert.title.split(' · ').slice(1).join(' · ') || alert.title;
      nearest[alert.stockCode] = { kind, days };
    }
  }
  return nearest;
}

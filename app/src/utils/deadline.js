import { dDay } from './date';

// Why: 제목은 "회사 · 종류" 모양이다. 회사 이름은 따로 보여 주므로 종류만 쓴다
function kindOf(title) {
  return title.split(' · ').slice(1).join(' · ') || title;
}

// 오늘부터 withinDays일 뒤까지(둘 다 포함) 마감인 알림을 빠른 순으로. days(남은 날)와 kind(종류)를 붙여 준다
export function upcomingDeadlines(alerts, withinDays, today = new Date()) {
  return alerts
    .filter((alert) => alert.deadline)
    .map((alert) => ({ ...alert, days: dDay(alert.deadline, today), kind: kindOf(alert.title) }))
    .filter((alert) => alert.days >= 0 && alert.days <= withinDays)
    .sort((a, b) => a.days - b.days); // Why: 같은 날짜는 서버가 준 순서(최근 공시 먼저)가 유지된다
}

// Why: /api/alerts 결과에서 종목마다 "오늘 이후 가장 빠른 마감" 하나만 고른다
export function nearestDeadlines(alerts, today = new Date()) {
  const nearest = {};
  for (const alert of alerts) {
    if (!alert.deadline) continue;
    const days = dDay(alert.deadline, today);
    if (days < 0) continue; // Why: 지난 마감은 할 수 있는 일이 없다

    const current = nearest[alert.stockCode];
    if (!current || days < current.days) {
      nearest[alert.stockCode] = { kind: kindOf(alert.title), days };
    }
  }
  return nearest;
}

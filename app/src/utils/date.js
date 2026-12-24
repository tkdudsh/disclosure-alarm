// Why: toLocaleDateString은 기기 언어에 따라 달라져서 요일 이름을 직접 둔다
const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토'];

// 예: "12월 23일 수요일"
export function formatKoreanDate(date = new Date()) {
  return `${date.getMonth() + 1}월 ${date.getDate()}일 ${WEEKDAYS[date.getDay()]}요일`;
}

const DAY_MS = 24 * 60 * 60 * 1000;

// 'YYYY-MM-DD'까지 남은 날 수. 오늘이면 0, 지났으면 음수
export function dDay(dateText, today = new Date()) {
  const [year, month, day] = dateText.split('-').map(Number);
  // Why: new Date('2026-12-24')는 UTC로 읽혀 하루가 밀릴 수 있다. 양쪽 다 "날짜만"을 UTC로 만들어 뺀다
  const target = Date.UTC(year, month - 1, day);
  const base = Date.UTC(today.getFullYear(), today.getMonth(), today.getDate());
  return (target - base) / DAY_MS;
}

export function formatDDay(days) {
  return days === 0 ? 'D-day' : `D-${days}`;
}

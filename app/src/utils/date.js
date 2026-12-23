// Why: toLocaleDateString은 기기 언어에 따라 달라져서 요일 이름을 직접 둔다
const WEEKDAYS = ['일', '월', '화', '수', '목', '금', '토'];

// 예: "12월 23일 수요일"
export function formatKoreanDate(date = new Date()) {
  return `${date.getMonth() + 1}월 ${date.getDate()}일 ${WEEKDAYS[date.getDay()]}요일`;
}

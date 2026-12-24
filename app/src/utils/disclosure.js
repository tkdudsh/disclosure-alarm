import { formatMonthDay } from './date';

// Why: 서버의 ScheduleKind 값을 쉬운 말로 바꾼다. 기준일은 배당·무상증자·유상증자가 같이 써서 "배당기준일"이라고 하지 않는다
const SCHEDULE_LABELS = {
  EFFECTIVE_DATE: '효력 발생일',
  RECORD_DATE: '기준일',
  LAST_BUY_DAY: '매수 마감일',
  EX_RIGHTS_DATE: '권리락·배당락일',
  SUBSCRIPTION: '청약 기간',
  TRADING_HALT: '거래정지 기간',
  LAST_TRADING_DAY: '정지 전 마지막 거래일',
  OBJECTION_NOTICE: '반대의사 통지 기간',
  APPRAISAL_RIGHT: '매수청구 기간',
  CONVERSION: '전환·교환 청구 기간',
  MEETING: '주주총회',
  TENDER_PERIOD: '공개매수 기간',
  LISTING: '신주 상장일',
  PAYMENT: '지급일',
};

export function scheduleLabel(kind) {
  return SCHEDULE_LABELS[kind] ?? '기타 일정'; // Why: 서버에 새 종류가 생겨도 영어 이름이 그대로 보이지 않게 한다
}

// "12.31" 또는 "12.21 ~ 01.11"
export function formatDateRange(startDate, endDate) {
  if (!endDate || endDate === startDate) return formatMonthDay(startDate);
  return `${formatMonthDay(startDate)} ~ ${formatMonthDay(endDate)}`;
}

// Why: "회사 · 종류"에서 종류만 제목으로 쓴다. 회사 이름은 제목 위에 따로 나온다
export function detailTitle(title) {
  const parts = (title ?? '').split(' · ');
  return parts.length > 1 ? parts.slice(1).join(' · ') : '공시';
}

export function documentErrorMessage(code) {
  if (code === 'DART_NO_DATA' || code === 'DART_NO_FILE') {
    return { text: 'DART에 아직 원문이 없어요', retry: false };
  }
  // Why: 우리 DB에 없는 공시는 다시 눌러도 같아서 "다시 시도"를 빼고, 나머지는 잠깐의 문제일 수 있어 둔다
  return { text: '원문을 불러오지 못했어요', retry: code !== 'DISCLOSURE_NOT_FOUND' };
}

// Why: 원문을 처음 띄우는 주소(baseUrl, about:, data:)만 WebView에 두고 나머지는 폰 브라우저로 보낸다
export function isExternalLink(url, baseUrl) {
  if (/^(about|data):/.test(url)) return false;
  const page = url.split('#')[0].replace(/\/$/, '');
  return page !== baseUrl;
}

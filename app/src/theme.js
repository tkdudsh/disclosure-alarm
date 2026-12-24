// Why: 색·간격·글자 크기를 한 곳에 모아 두면 디자인을 바꿀 때 이 파일만 고치면 된다

export const colors = {
  text: '#111111',
  sub: '#6B6B6B',
  line: '#E6E6E6',
  bg: '#FFFFFF',
  pressed: '#F2F2F2', // Why: 줄을 누르는 동안의 옅은 회색 바탕
  accent: '#D93025', // Why: 강조색은 하나뿐. 7일 이내 마감에만 쓴다
};

export const space = {
  xs: 4,
  sm: 8,
  md: 12,
  lg: 16,
  screen: 20, // Why: 화면 좌우 여백
  section: 40,
};

export const size = {
  touch: 48, // Why: 손가락으로 누르기 편한 최소 크기
  tabBar: 56, // Why: 기기 아래 안전 영역은 여기에 더해진다
  tabIcon: 24,
  tabUnderline: 2,
  icon: 24,
  border: 1,
  swipeAction: 80, // Why: 밀었을 때 나오는 삭제 버튼의 폭
  leadColumn: 56, // Why: 목록 왼쪽 칸(D-day, 접수일). 폭이 같아야 가운데 글이 세로로 맞는다
  welcomeIcon: 40,
};

export const radius = {
  input: 4, // Why: 신문처럼 담백하게, 모서리는 아주 조금만 둥글린다
};

// Why: 마감이 이 날 수 안이면 빨강으로 보여 준다
export const urgentDays = 7;

export const timing = {
  searchDebounce: 300, // Why: 입력을 멈춘 뒤 이만큼 지나면 검색한다(ms)
};

// Why: 안드로이드는 fontWeight가 안 먹는 경우가 있어 굵기마다 글꼴 이름을 따로 둔다
export const fonts = {
  regular: 'Pretendard-Regular',
  medium: 'Pretendard-Medium',
  bold: 'Pretendard-Bold',
};

// Why: 크기와 줄 높이를 짝으로 묶어 화면마다 다르게 쓰지 않게 한다
export const text = {
  caption: { fontFamily: fonts.regular, fontSize: 13, lineHeight: 18 },
  captionStrong: { fontFamily: fonts.medium, fontSize: 13, lineHeight: 18 },
  body: { fontFamily: fonts.regular, fontSize: 15, lineHeight: 22 },
  bodyStrong: { fontFamily: fonts.medium, fontSize: 15, lineHeight: 22 },
  title: { fontFamily: fonts.bold, fontSize: 17, lineHeight: 24 },
  heading: { fontFamily: fonts.bold, fontSize: 22, lineHeight: 30 },
};

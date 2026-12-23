# DART 공시 알림 앱 (app/)

React Native + Expo 앱이다. 사용자는 React Native를 배우는 중이므로 설명은 쉬운 한국어로 한다.
`server/`는 별도의 Spring 서버다. 앱 작업에서는 건드리지 않는다.

## 코드

- JavaScript만 쓴다. 컴포넌트는 `.jsx`, 나머지는 `.js`. TypeScript는 쓰지 않는다.
- 화면 이동은 React Navigation(native-stack + bottom-tabs)을 쓴다. Expo Router는 쓰지 않는다.
  - 화면은 `src/screens/`, 내비게이터는 `src/navigation/`에 둔다.
  - 기본 헤더와 기본 탭 바는 쓰지 않는다. 제목은 `Header.jsx`, 탭 바는 `TabBar.jsx`로 그린다.
- 비동기는 `async`/`await`를 쓴다.
- 서버 호출은 `src/api/client.js`를 거친다. 서버 주소는 `.env.local`의 `EXPO_PUBLIC_API_URL`이다.
- 코드 결정마다 한 줄짜리 `// Why:` 주석을 단다.

## 디자인

- 신문처럼 정보 위주로 담백하게 만든다.
- 금지: 그라데이션, 그림자, 이모지, 모든 것을 감싸는 둥근 카드, 보라·네온 색.
- 강조색은 빨강(`colors.accent`) 하나뿐이고, 7일 이내 마감에만 쓴다.
- 색·간격·글자 크기는 `src/theme.js`에만 둔다. 화면 코드에 `padding: 13` 같은 숫자를 직접 쓰지 않는다.
- 간격은 4의 배수만 쓴다.
- 모든 글자는 `src/components/Txt.jsx`로 쓴다. React Native의 `Text`를 화면에서 직접 쓰지 않는다.
- 글꼴은 Pretendard다. 굵기는 `fontWeight`가 아니라 굵기별 `fontFamily`로 정한다.
- 날짜와 숫자에는 tabular-nums(`Txt`의 `num`)를 쓴다.
- 누르는 영역은 최소 48이다.

## 작업 규칙

- 새 패키지는 설치 전에 사용자에게 먼저 묻는다. 설치는 `npx expo install <패키지>`로 한다.
- 커밋과 push는 하지 않는다. 커밋 메시지만 제안한다.
- `.env.local`은 커밋하지 않는다.
- `npx expo start`는 사용자가 직접 실행한다.

## Expo 문서

Expo는 SDK마다 API가 바뀐다. Expo나 React Native API를 쓰기 전에 `package.json`의 `expo` 주 버전을 확인하고,
그 버전의 문서(`https://docs.expo.dev/versions/v<주 버전>.0.0/`)를 읽는다. 전체 색인은 `https://docs.expo.dev/llms.txt`다.
문서의 Expo Router 안내는 이 프로젝트에 적용하지 않는다.

`ios/`, `android/` 폴더는 Expo가 만드는 것이므로 직접 만들거나 고치지 않는다. 네이티브 설정은 `app.json`에서 한다.

## 확인

- `npx expo install --check` : 패키지 버전이 SDK와 맞는지 확인한다.

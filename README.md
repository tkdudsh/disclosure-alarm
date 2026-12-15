# disclosure-alarm

소액 적립식 투자자를 위한 DART 공시 알림 앱. 공시로 확정된 "내 주식에 생기는 일"만 미리, 쉽게 알려준다.

## 구조

- `server/` Spring Boot API
- `app/` React Native (Expo) 앱
- `docs/samples/` DART API 응답 예시

## 실행에 필요한 환경변수

값은 저장소에 올리지 않는다.

- `DB_USERNAME`
- `DB_PASSWORD`
- `DART_API_KEY`

## Why 기록 규칙

- 핵심 코드에는 `// Why:` 주석을 단다.
- 커밋 메시지는 "무엇을 + 왜"를 쓴다.
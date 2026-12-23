// Why: EXPO_PUBLIC_ 값은 점(.)으로 그대로 적어야 Expo가 앱에 넣어 준다
const BASE_URL = process.env.EXPO_PUBLIC_API_URL;
const TIMEOUT_MS = 10000;

// Why: 화면이 code로 오류 종류를 구분할 수 있게 모든 오류를 같은 모양으로 만든다
function apiError(code, message) {
  const error = new Error(message);
  error.name = 'ApiError';
  error.code = code;
  return error;
}

function parseJson(text) {
  try {
    return JSON.parse(text);
  } catch {
    return null; // Why: 오류 페이지처럼 JSON이 아닌 응답도 있어서 여기서 멈추지 않는다
  }
}

export async function getJson(path) {
  if (!BASE_URL) {
    throw apiError('NETWORK', '서버 주소가 설정되지 않았어요');
  }

  // Why: fetch에는 시간 제한이 없어서 10초가 지나면 직접 끊는다
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), TIMEOUT_MS);
  try {
    const response = await fetch(BASE_URL + path, {
      headers: { Accept: 'application/json' },
      signal: controller.signal,
    });
    const body = parseJson(await response.text());

    if (!response.ok) {
      // Why: 서버가 {code, message}를 안 주는 오류도 있어서 기본값을 둔다
      throw apiError(body?.code ?? `HTTP_${response.status}`, body?.message ?? `서버 오류 (${response.status})`);
    }
    if (body === null) {
      throw apiError('BAD_RESPONSE', '서버 응답을 읽을 수 없어요');
    }
    return body;
  } catch (error) {
    if (controller.signal.aborted) {
      throw apiError('TIMEOUT', '서버가 10초 안에 대답하지 않았어요');
    }
    if (error.name === 'ApiError') {
      throw error;
    }
    throw apiError('NETWORK', '서버에 연결할 수 없어요');
  } finally {
    clearTimeout(timer); // Why: 끝난 요청의 타이머가 남지 않게 한다
  }
}

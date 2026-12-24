// Why: EXPO_PUBLIC_ 값은 점(.)으로 그대로 적어야 Expo가 앱에 넣어 준다
export const BASE_URL = process.env.EXPO_PUBLIC_API_URL;
const TIMEOUT_MS = 10000;
// Why: 원문은 서버가 처음 한 번 DART에서 받아 정리하느라 더 오래 걸린다
const DOCUMENT_TIMEOUT_MS = 30000;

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

// Why: JSON이든 HTML이든 시간 제한과 오류 처리는 같아서 한 곳에서 한다
async function request(path, accept, timeoutMs) {
  if (!BASE_URL) {
    throw apiError('NETWORK', '서버 주소가 설정되지 않았어요');
  }

  // Why: fetch에는 시간 제한이 없어서 정해 둔 시간이 지나면 직접 끊는다
  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), timeoutMs);
  try {
    const response = await fetch(BASE_URL + path, {
      headers: { Accept: accept },
      signal: controller.signal,
    });
    const text = await response.text();

    if (!response.ok) {
      const body = parseJson(text);
      // Why: 서버가 {code, message}를 안 주는 오류도 있어서 기본값을 둔다
      throw apiError(body?.code ?? `HTTP_${response.status}`, body?.message ?? `서버 오류 (${response.status})`);
    }
    return text;
  } catch (error) {
    if (controller.signal.aborted) {
      throw apiError('TIMEOUT', `서버가 ${timeoutMs / 1000}초 안에 대답하지 않았어요`);
    }
    if (error.name === 'ApiError') {
      throw error;
    }
    throw apiError('NETWORK', '서버에 연결할 수 없어요');
  } finally {
    clearTimeout(timer); // Why: 끝난 요청의 타이머가 남지 않게 한다
  }
}

export async function getJson(path) {
  const body = parseJson(await request(path, 'application/json', TIMEOUT_MS));
  if (body === null) {
    throw apiError('BAD_RESPONSE', '서버 응답을 읽을 수 없어요');
  }
  return body;
}

export function getText(path) {
  // Why: 성공은 HTML, 실패는 JSON이라 둘 다 받겠다고 알린다
  return request(path, 'text/html, application/json', DOCUMENT_TIMEOUT_MS);
}

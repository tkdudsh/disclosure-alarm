// Why: 화면·저장소와 상관없는 규칙만 모아 두면 따로 확인하기 쉽다

export const MAX_STOCKS = 50; // Why: 서버 /api/alerts의 한도와 같다

export function addStock(stocks, company, addedAt) {
  if (stocks.some((s) => s.stockCode === company.stockCode)) {
    return { stocks, reason: 'DUPLICATE' };
  }
  if (stocks.length >= MAX_STOCKS) {
    return { stocks, reason: 'LIMIT' };
  }
  const { stockCode, corpName, market } = company; // Why: 정해 둔 값만 저장한다
  return { stocks: [...stocks, { stockCode, corpName, market, addedAt }], reason: null };
}

export function removeStock(stocks, stockCode) {
  return stocks.filter((s) => s.stockCode !== stockCode);
}

// Why: 저장된 값이 없거나 깨져 있어도 앱이 죽지 않고 빈 목록으로 시작한다
export function parseStocks(text) {
  try {
    const value = JSON.parse(text);
    return Array.isArray(value) ? value.filter((s) => s?.stockCode) : [];
  } catch {
    return [];
  }
}

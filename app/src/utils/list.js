// Why: 새 공시가 올라오면 페이지가 한 칸씩 밀려, 다음 페이지에 이미 본 공시가 다시 올 수 있다
export function appendUnique(items, incoming) {
  const seen = new Set(items.map((item) => item.rceptNo));
  const added = incoming.filter((item) => {
    if (seen.has(item.rceptNo)) return false;
    seen.add(item.rceptNo);
    return true;
  });
  return [...items, ...added];
}

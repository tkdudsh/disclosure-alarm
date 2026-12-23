-- 이미 만든 company 표에 featured 칸을 더한다. 한 번만 실행한다.
USE disclosure;

-- Why: DEFAULT FALSE라서 기존 회사와 앞으로 들어올 회사가 모두 '주요 기업 아님'으로 시작한다
ALTER TABLE company ADD COLUMN featured BOOLEAN NOT NULL DEFAULT FALSE AFTER market;

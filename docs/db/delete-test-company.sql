-- CompanyFeaturedRepositoryTest가 쓰는 가짜 회사(T0000001)가 남아 있을 때 지운다.
USE disclosure;

-- Why: 지우기 전에 무엇이 지워지는지 먼저 본다. 결과가 없으면 지울 것도 없다
SELECT corp_code, stock_code, corp_name, updated_at FROM company WHERE corp_code = 'T0000001';

-- Why: DART의 회사 코드는 숫자 8자리라서 T로 시작하는 이 행은 실제 회사와 겹치지 않는다
DELETE FROM company WHERE corp_code = 'T0000001';

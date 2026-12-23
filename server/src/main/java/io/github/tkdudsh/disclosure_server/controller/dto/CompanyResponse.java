package io.github.tkdudsh.disclosure_server.controller.dto;

import io.github.tkdudsh.disclosure_server.entity.Company;

// 2-9: 종목 검색 결과 한 줄. corpCode는 앱에 필요 없어서 보내지 않는다
public record CompanyResponse(String stockCode, String corpName, String market) {

    public static CompanyResponse of(Company c) {
        return new CompanyResponse(c.getStockCode(), c.getCorpName(), c.getMarket());
    }
}
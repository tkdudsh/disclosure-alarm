package io.github.tkdudsh.disclosure_server.client.dto;

// Why: corpCode.xml의 <list> 한 줄. 우리가 쓰는 세 칸만 담는다
public record CorpCodeRow(String corpCode, String corpName, String stockCode) {

    // Why: 비상장 회사는 종목코드가 공백 한 칸(" ")이라 isBlank로 거른다
    public boolean isListed() {
        return stockCode != null && !stockCode.isBlank();
    }
}
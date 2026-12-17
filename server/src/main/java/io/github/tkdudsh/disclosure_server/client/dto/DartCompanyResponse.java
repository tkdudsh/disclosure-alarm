package io.github.tkdudsh.disclosure_server.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)   // Why: 대표자, 주소 같은 안 쓰는 칸은 무시한다
public record DartCompanyResponse(
        String status,
        String message,
        @JsonProperty("corp_code") String corpCode,
        @JsonProperty("corp_name") String corpName,
        @JsonProperty("stock_code") String stockCode,
        @JsonProperty("corp_cls") String corpCls   // Why: Y 코스피, K 코스닥, N 코넥스, E 기타
) { }
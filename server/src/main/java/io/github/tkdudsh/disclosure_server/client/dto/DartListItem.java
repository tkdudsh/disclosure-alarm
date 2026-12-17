package io.github.tkdudsh.disclosure_server.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

// Why: DART 값은 전부 글자로 받는다. 날짜·숫자 변환은 DartValueParser가 맡는다
@JsonIgnoreProperties(ignoreUnknown = true)
public record DartListItem(
        @JsonProperty("corp_code") String corpCode,
        @JsonProperty("corp_name") String corpName,
        @JsonProperty("stock_code") String stockCode,
        @JsonProperty("corp_cls") String corpCls,   // Y 코스피, K 코스닥, N 코넥스, E 기타
        @JsonProperty("report_nm") String reportNm,
        @JsonProperty("rcept_no") String rceptNo,
        @JsonProperty("flr_nm") String flrNm,
        @JsonProperty("rcept_dt") String rceptDt,   // "20261210" 형식
        String rm
) { }
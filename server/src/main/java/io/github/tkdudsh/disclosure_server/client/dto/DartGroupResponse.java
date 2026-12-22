package io.github.tkdudsh.disclosure_server.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

// Why: 증권신고서 상세 API는 결과를 그룹(일반사항, 증권의종류 등)으로 나눠 준다
@JsonIgnoreProperties(ignoreUnknown = true)
public record DartGroupResponse(
        String status,
        String message,
        List<Group> group
) {
    // Why: 그룹 하나 = 제목 + 줄 목록. 줄은 다른 상세 API처럼 "칸 이름 → 값"이다
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Group(String title, List<Map<String, String>> list) { }
}
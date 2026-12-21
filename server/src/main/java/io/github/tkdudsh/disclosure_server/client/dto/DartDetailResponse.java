package io.github.tkdudsh.disclosure_server.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.Map;

// Why: 상세 API는 종류마다 칸이 달라서, 한 줄을 "칸 이름 → 값" 지도로 받는다
@JsonIgnoreProperties(ignoreUnknown = true)
public record DartDetailResponse(
        String status,
        String message,
        List<Map<String, String>> list
) { }
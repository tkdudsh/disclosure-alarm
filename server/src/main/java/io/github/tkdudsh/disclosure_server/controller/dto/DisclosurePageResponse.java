package io.github.tkdudsh.disclosure_server.controller.dto;

import java.util.List;

// Why: 앱은 '더 보기'를 띄울지만 알면 되므로 전체 개수 대신 다음 페이지 유무만 보낸다
public record DisclosurePageResponse(List<DisclosureSummaryResponse> items, boolean hasNext) {
}

package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.AlertResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.CompanyResponse;
import io.github.tkdudsh.disclosure_server.service.AppQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

// 2-9: 앱이 부르는 창구. 규칙은 서비스에 두고 여기서는 요청을 받아 넘기기만 한다
@RestController
@RequestMapping("/api")
public class AppApiController {

    private final AppQueryService queryService;

    public AppApiController(AppQueryService queryService) {
        this.queryService = queryService;
    }

    /** 예: GET /api/companies?q=코윈 */
    @GetMapping("/companies")
    public List<CompanyResponse> searchCompanies(@RequestParam String q) {
        return queryService.searchCompanies(q);
    }

    /** 예: GET /api/alerts?stockCodes=005930,000660 */
    @GetMapping("/alerts")
    public List<AlertResponse> alerts(@RequestParam List<String> stockCodes) {
        // Why: 너무 큰 요청은 서버를 느리게 한다. 잘못된 요청(400)으로 돌려보낸다
        if (stockCodes.size() > AppQueryService.MAX_STOCKS) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "종목은 한 번에 " + AppQueryService.MAX_STOCKS + "개까지 조회할 수 있어요");
        }
        return queryService.alerts(stockCodes);
    }
}
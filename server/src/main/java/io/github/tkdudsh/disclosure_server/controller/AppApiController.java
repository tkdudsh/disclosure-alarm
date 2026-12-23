package io.github.tkdudsh.disclosure_server.controller;

import io.github.tkdudsh.disclosure_server.controller.dto.AlertResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.CompanyResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureDetailResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DisclosurePageResponse;
import io.github.tkdudsh.disclosure_server.controller.dto.DisclosureSummaryResponse;
import io.github.tkdudsh.disclosure_server.service.AppQueryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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

    /** 예: GET /api/disclosures/featured?page=0&size=5 */
    @GetMapping("/disclosures/featured")
    public DisclosurePageResponse featuredDisclosures(@RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "5") int size) {
        // Why: 음수 페이지나 너무 큰 크기는 서버 오류(500)가 되거나 느려진다. 잘못된 요청(400)으로 돌려보낸다
        if (page < 0 || size < 1 || size > AppQueryService.MAX_PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "page는 0 이상, size는 1~" + AppQueryService.MAX_PAGE_SIZE + "이어야 해요");
        }
        return queryService.featuredDisclosures(page, size);
    }

    /** 예: GET /api/companies/005930/disclosures?all=false */
    @GetMapping("/companies/{stockCode}/disclosures")
    public List<DisclosureSummaryResponse> companyDisclosures(@PathVariable String stockCode,
                                                              @RequestParam(defaultValue = "false") boolean all) {
        // Why: 없는 종목코드를 빈 목록으로 돌려주면 오타를 알 수 없다. 404로 알려 준다
        return queryService.companyDisclosures(stockCode, all)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "없는 종목코드예요"));
    }

    /** 예: GET /api/disclosures/20261222000001 */
    @GetMapping("/disclosures/{rceptNo}")
    public DisclosureDetailResponse disclosureDetail(@PathVariable String rceptNo) {
        return queryService.disclosureDetail(rceptNo)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "없는 공시예요"));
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
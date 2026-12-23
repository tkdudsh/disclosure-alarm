package io.github.tkdudsh.disclosure_server.client;

import io.github.tkdudsh.disclosure_server.client.dto.DartCompanyResponse;
import io.github.tkdudsh.disclosure_server.client.dto.DartDetailResponse;
import io.github.tkdudsh.disclosure_server.client.dto.DartGroupResponse;
import io.github.tkdudsh.disclosure_server.client.dto.DartListResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.io.ByteArrayInputStream;            // 2-6f
import java.io.IOException;                     // 2-6f
import java.nio.charset.StandardCharsets;       // 2-6f
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;                 // 2-6f
import java.util.List;
import java.util.Map;
import java.util.Set;                           // 2-6f-4
import java.util.regex.Matcher;                 // 2-6f-4
import java.util.regex.Pattern;                 // 2-6f-4
import java.util.zip.ZipEntry;                  // 2-6f
import java.util.zip.ZipInputStream;            // 2-6f

@Component   // Why: Spring이 하나만 만들어서 필요한 곳(Service)에 넣어 준다
public class DartClient {

    // Why: DART는 날짜를 20261216 형식으로 받는다
    private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");
    // Why: 한 번에 최대 100건을 받아 호출 횟수를 줄인다 (기본값은 10건)
    private static final int PAGE_SIZE = 100;

    // 2-6f-4: 원문이 없을 때 DART가 주는 상태 코드. 이 둘은 "없음", 나머지(키 오류·한도 초과)는 오류로 본다
    private static final Set<String> NO_DOCUMENT = Set.of("013", "014");
    // 2-6f-4: 오류 XML의 <status>014</status>에서 숫자만 꺼낸다
    private static final Pattern STATUS = Pattern.compile("<status>\\s*(\\d+)\\s*</status>");

    private final RestClient restClient;
    private final DartProperties properties;

    public DartClient(DartProperties properties) {
        // Why: 기본 주소를 한 번만 정해 두고, 요청마다 뒤쪽 경로(/list.json)만 붙인다
        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .build();
        this.properties = properties;
    }

    /** 공시 목록 한 페이지를 최신순으로 가져온다 */
    public DartListResponse fetchList(LocalDate from, LocalDate to, int pageNo) {
        DartListResponse response = restClient.get()
                .uri(uri -> uri.path("/list.json")
                        .queryParam("crtfc_key", properties.apiKey())
                        .queryParam("bgn_de", from.format(YMD))
                        .queryParam("end_de", to.format(YMD))
                        .queryParam("page_no", pageNo)
                        .queryParam("page_count", PAGE_SIZE)
                        .queryParam("sort", "date")
                        .queryParam("sort_mth", "desc")   // Why: 최신순. 이미 아는 공시를 만나면 거기서 멈출 수 있다
                        .build())
                .retrieve()
                .body(DartListResponse.class);       // Why: 응답 JSON을 DTO로 바로 바꿔 받는다

        return checkStatus(response);
    }

    /** 전체 회사 목록 zip 파일을 받는다 */
    public byte[] fetchCorpCodeZip() {
        byte[] body = restClient.get()
                .uri(uri -> uri.path("/corpCode.xml")
                        .queryParam("crtfc_key", properties.apiKey())
                        .build())
                .retrieve()
                .body(byte[].class);   // Why: zip은 글자가 아니라 파일이라 byte 배열 그대로 받는다

        // Why: 키가 틀리면 zip 대신 오류 XML이 온다. zip 파일은 항상 'PK' 두 글자로 시작한다
        if (body == null || body.length < 2 || body[0] != 'P' || body[1] != 'K') {
            throw new DartApiException("corpCode 응답이 zip이 아님 (키를 확인)", null);
        }
        return body;
    }

    /** 회사 한 곳의 상세 정보(시장 구분 포함)를 받는다 */
    public DartCompanyResponse fetchCompany(String corpCode) {
        DartCompanyResponse response = restClient.get()
                .uri(uri -> uri.path("/company.json")
                        .queryParam("crtfc_key", properties.apiKey())
                        .queryParam("corp_code", corpCode)
                        .build())
                .retrieve()
                .body(DartCompanyResponse.class);

        if (response == null) {
            throw new DartApiException("응답이 비어 있음", null);
        }
        if (!"000".equals(response.status())) {   // Why: 회사 상세는 반드시 있어야 하므로 013도 오류로 본다
            throw new DartApiException(response.message(), response.status());
        }
        return response;
    }

    /** 상세 API(예: fricDecsn)에서 그 회사가 그 날 낸 보고서들을 가져온다 */
    public List<Map<String, String>> fetchDetail(String apiName, String corpCode, LocalDate from, LocalDate to) {
        DartDetailResponse response = restClient.get()
                .uri(uri -> uri.path("/" + apiName + ".json")
                        .queryParam("crtfc_key", properties.apiKey())
                        .queryParam("corp_code", corpCode)
                        .queryParam("bgn_de", from.format(YMD))
                        .queryParam("end_de", to.format(YMD))
                        .build())
                .retrieve()
                .body(DartDetailResponse.class);

        if (response == null) {
            throw new DartApiException("응답이 비어 있음", null);
        }
        return switch (response.status()) {
            case "000" -> response.list() == null ? List.of() : response.list();
            case "013" -> List.of();   // Why: 데이터 없음. 처리 서비스가 NO_DATA로 표시한다
            default -> throw new DartApiException(response.message(), response.status());
        };
    }

    /** 그룹으로 나뉜 상세 API(예: estkRs)를 "그룹 제목 → 줄 목록"으로 가져온다 */
    public Map<String, List<Map<String, String>>> fetchGroups(String apiName, String corpCode, LocalDate from, LocalDate to) {
        DartGroupResponse response = restClient.get()
                .uri(uri -> uri.path("/" + apiName + ".json")
                        .queryParam("crtfc_key", properties.apiKey())
                        .queryParam("corp_code", corpCode)
                        .queryParam("bgn_de", from.format(YMD))
                        .queryParam("end_de", to.format(YMD))
                        .build())
                .retrieve()
                .body(DartGroupResponse.class);

        if (response == null) {
            throw new DartApiException("응답이 비어 있음", null);
        }
        return switch (response.status()) {
            case "000" -> toGroupMap(response.group());
            case "013" -> Map.of();
            default -> throw new DartApiException(response.message(), response.status());
        };
    }

    /** 2-6f: 공시 원문(zip)을 받아 "파일 이름 → 내용(XML 글자)"으로 돌려준다. 원문이 없으면 빈 지도 */
    public Map<String, String> fetchDocument(String rceptNo) {
        try {
            return downloadDocument(rceptNo);
        } catch (DartApiException e) {
            // 2-6f-4: 원문이 없는 건 DART 고장이 아니다. 빈 결과를 돌려주면 서비스가 NO_DATA로 넘긴다
            //         여기서 멈추면 이 공시가 대기열 맨 앞에 남아 뒤의 공시가 영영 처리되지 않는다
            // Why: Set.of는 null을 물으면 오류가 나므로 상태 코드가 있는지 먼저 본다
            if (e.getStatus() != null && NO_DOCUMENT.contains(e.getStatus())) {
                return Map.of();
            }
            throw e;
        }
    }

    // Why: 앱에는 013과 014를 구분해 알려야 해서, 없음도 상태 코드를 담은 예외로 던지는 메서드를 둔다
    public Map<String, String> downloadDocument(String rceptNo) {
        byte[] body = restClient.get()
                .uri(uri -> uri.path("/document.xml")
                        .queryParam("crtfc_key", properties.apiKey())
                        .queryParam("rcept_no", rceptNo)
                        .build())
                .retrieve()
                .body(byte[].class);   // Why: zip 파일이라 byte 배열 그대로 받는다 (회사 목록과 같은 방식)

        return readDocument(body);
    }

    // Why: static이고 private이 아니라서 DART를 부르지 않고 테스트할 수 있다 (같은 패키지)
    static Map<String, String> readDocument(byte[] body) {
        // Why: 원문이 없거나 키가 틀리면 zip 대신 오류 XML이 온다
        if (body == null || body.length < 2 || body[0] != 'P' || body[1] != 'K') {
            String text = body == null ? "" : new String(body, StandardCharsets.UTF_8);
            throw new DartApiException("원문 응답이 zip이 아님: "
                    + text.substring(0, Math.min(200, text.length())), errorStatus(text));   // 2-6f-4
        }
        return unzip(body);
    }

    // 2-6f-4: 오류 XML에서 <status>숫자</status>를 꺼낸다. 없으면 null
    // Why: static이고 private이 아니라서 DART를 부르지 않고 테스트할 수 있다 (같은 패키지)
    static String errorStatus(String text) {
        Matcher m = STATUS.matcher(text);
        return m.find() ? m.group(1) : null;
    }

    // Why: 그룹을 제목으로 바로 찾을 수 있게 지도로 바꾼다
    private static Map<String, List<Map<String, String>>> toGroupMap(List<DartGroupResponse.Group> groups) {
        Map<String, List<Map<String, String>>> map = new HashMap<>();
        if (groups != null) {
            for (DartGroupResponse.Group group : groups) {
                map.put(group.title(), group.list() == null ? List.of() : group.list());
            }
        }
        return map;
    }

    // 2-6f
    // Why: zip 안의 파일을 하나씩 꺼내 글자로 바꾼다. 순서를 지키려고 LinkedHashMap을 쓴다
    // Why: try ( ... ) 안에서 연 스트림은 블록이 끝나면 자동으로 닫힌다 (try-with-resources)
    private static Map<String, String> unzip(byte[] zip) {
        Map<String, String> files = new LinkedHashMap<>();
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(zip))) {
            ZipEntry entry;
            while ((entry = in.getNextEntry()) != null) {
                files.put(entry.getName(), new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new DartApiException("원문 zip을 풀 수 없음: " + e.getMessage(), null);
        }
        return files;
    }

    // Why: DART는 오류여도 HTTP 상태는 200(성공)으로 보내고 status 칸에만 표시한다. 그래서 직접 확인한다
    private DartListResponse checkStatus(DartListResponse response) {
        if (response == null) {
            throw new DartApiException("응답이 비어 있음", null);
        }
        return switch (response.status()) {
            case "000" -> response;
            // Why: "데이터 없음"은 오류가 아니라 새 공시가 0건이라는 뜻이다. 빈 목록으로 돌려준다
            case "013" -> new DartListResponse("013", response.message(), 1, 0, 0, List.of());
            default -> throw new DartApiException(response.message(), response.status());
        };
    }
}
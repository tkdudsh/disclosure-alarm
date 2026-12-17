package io.github.tkdudsh.disclosure_server.classifier;

import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.client.dto.DartListItem;
import io.github.tkdudsh.disclosure_server.client.dto.DartListResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

// Why: DART를 1,300번쯤 부르는 무거운 작업이다. 환경 변수를 켰을 때만 실행되게 막아 둔다
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "RUN_COLLECTOR", matches = "true")
class FormNameCollectorTest {

    @Autowired
    DartClient dartClient;

    // Why: 서식 하나에 대해 모으는 정보
    private static class FormStat {
        final String baseForm;
        final String example;
        final Set<String> filers = new TreeSet<>();
        int count;

        FormStat(String baseForm, String example) {
            this.baseForm = baseForm;
            this.example = example;
        }

        void add(String flrNm) {
            count++;
            // Why: 거래소(유가증권시장본부·코스닥시장본부)가 낸 공시인지 회사가 낸 공시인지 구분
            filers.add(flrNm != null && flrNm.contains("시장본부") ? "거래소" : "회사");
        }
    }

    @Test
    void 최근_3개월_서식명을_모은다() throws IOException, InterruptedException {
        LocalDate to = LocalDate.now();
        LocalDate from = to.minusDays(89);   // Why: 회사를 지정하지 않으면 조회 기간이 최대 3개월이다

        Map<String, FormStat> stats = new TreeMap<>();   // Why: 서식 키 가나다순으로 정렬해 비슷한 서식끼리 모인다
        int page = 1;
        int totalPage = 1;

        while (page <= totalPage) {
            DartListResponse response = dartClient.fetchList(from, to, page);
            totalPage = response.totalPage() == null ? 0 : response.totalPage();

            for (DartListItem item : response.list()) {
                ParsedTitle title = TitleParser.parse(item.reportNm());
                stats.computeIfAbsent(title.formKey(),
                                key -> new FormStat(title.baseForm(), item.reportNm().trim()))
                        .add(item.flrNm());
            }

            if (page % 100 == 0) {
                System.out.println(page + " / " + totalPage + " 페이지");
            }
            page++;
            Thread.sleep(100);   // Why: DART를 너무 빠르게 부르지 않는다
        }

        // Why: 서버 폴더(server/)에서 실행되므로 한 칸 위의 docs/rules에 저장한다
        Path path = Path.of("..", "docs", "rules", "form-names.csv");
        Files.createDirectories(path.getParent());

        List<String> lines = new ArrayList<>();
        // Why: 맨 앞 \uFEFF(BOM)가 있어야 엑셀에서 한글이 깨지지 않는다
        lines.add("\uFEFF서식키,괄호앞서식명,건수,제출인,예시제목");
        stats.forEach((key, s) -> lines.add(String.join(",",
                csv(key), csv(s.baseForm), String.valueOf(s.count),
                csv(String.join("/", s.filers)), csv(s.example))));
        Files.write(path, lines, StandardCharsets.UTF_8);

        System.out.println("서식 " + stats.size() + "종류 저장: " + path.toAbsolutePath());
    }

    // Why: 쉼표나 따옴표가 든 제목도 CSV 한 칸에 들어가게 따옴표로 감싼다
    private static String csv(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
package io.github.tkdudsh.disclosure_server.service;

import io.github.tkdudsh.disclosure_server.client.DartApiException;
import io.github.tkdudsh.disclosure_server.client.DartClient;
import io.github.tkdudsh.disclosure_server.detail.DetailHandler;
import io.github.tkdudsh.disclosure_server.detail.DetailItem;
import io.github.tkdudsh.disclosure_server.entity.DetailStatus;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.repository.DisclosureRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
public class DetailProcessService {

    // 2-6e: 상세 API는 정정본을 '처음 낸 날'에 묶어 둔다. 6개월 전부터 조회해야 정정본도 찾을 수 있다
    private static final int LOOKBACK_MONTHS = 6;

    private final DartClient dartClient;
    private final DisclosureRepository disclosureRepository;
    private final DetailWriter detailWriter;
    private final JsonMapper jsonMapper;
    private final Map<String, DetailHandler> handlersByForm;   // 서식키 → 처리기

    // Why: List<DetailHandler>를 받으면 Spring이 @Component 처리기를 전부 찾아 넣어 준다
    public DetailProcessService(DartClient dartClient,
                                DisclosureRepository disclosureRepository,
                                DetailWriter detailWriter,
                                JsonMapper jsonMapper,
                                List<DetailHandler> handlers) {
        this.dartClient = dartClient;
        this.disclosureRepository = disclosureRepository;
        this.detailWriter = detailWriter;
        this.jsonMapper = jsonMapper;

        Map<String, DetailHandler> map = new HashMap<>();
        for (DetailHandler handler : handlers) {
            for (String formKey : handler.formKeys()) {
                // Why: 한 서식을 두 처리기가 맡으면 어느 쪽이 처리할지 모른다. 서버가 켜질 때 바로 멈춘다
                if (map.put(formKey, handler) != null) {
                    throw new IllegalStateException("서식키를 두 처리기가 맡음: " + formKey);
                }
            }
        }
        this.handlersByForm = Map.copyOf(map);
    }

    /** 대기 중인 공시를 최대 20건 처리하고, 완료한 수를 돌려준다 */
    public int processPending() {
        List<Disclosure> pending = disclosureRepository
                .findTop20ByDetailStatusAndReportNameInOrderByRceptNoAsc(DetailStatus.PENDING, handlersByForm.keySet());

        int done = 0;
        for (Disclosure disclosure : pending) {
            DetailHandler handler = handlersByForm.get(disclosure.getReportName());
            try {
                // Why: 인터넷 호출은 트랜잭션 밖에서 한다. DB 연결을 잡은 채 DART 응답을 기다리지 않는다
                // 2-6e: 공시 낸 날 하루가 아니라 6개월 전부터 그날까지 조회한다 (정정본·증권신고서 모두)
                LocalDate to = disclosure.getRceptDate();
                LocalDate from = to.minusMonths(LOOKBACK_MONTHS);

                // 2-6b2: DART 호출을 처리기에게 맡긴다. 응답 모양이 다른 증권신고서는 처리기가 알아서 맞춰 준다
                // 2-6f: 공시 전체를 넘긴다. 원문 처리기(배당)는 공시 번호로 원문을 받는다
                List<Map<String, String>> rows = handler.fetchFor(dartClient, disclosure, from, to);

                // Why: 6개월 안에 같은 종류 보고서가 여러 건일 수 있다. 접수번호로 내 공시를 찾는다   // 2-6e
                Optional<Map<String, String>> row = rows.stream()
                        .filter(r -> disclosure.getRceptNo().equals(r.get("rcept_no")))
                        .findFirst();

                if (row.isEmpty()) {
                    log.warn("상세 API에 공시가 없음: {} {}", disclosure.getRceptNo(), disclosure.getReportName());
                    detailWriter.mark(disclosure, DetailStatus.NO_DATA);
                    continue;
                }

                DetailItem item = new DetailItem(row.get(), jsonMapper.writeValueAsString(row.get()));
                detailWriter.write(disclosure, handler.handle(disclosure, item));
                done++;

            } catch (DartApiException e) {
                // Why: DART 쪽 문제(한도 초과 등). 남은 공시도 똑같이 실패하므로 멈추고, PENDING 그대로 다음 회차에 다시 한다
                log.error("상세 API 오류, 다음 회차에 다시: {} {}", disclosure.getRceptNo(), e.getMessage());
                break;
            } catch (RestClientException e) {
                // Why: 인터넷 끊김·시간 초과. 위와 같은 이유로 멈춘다
                log.error("상세 API 연결 실패, 다음 회차에 다시: {}", e.getMessage());
                break;
            } catch (RuntimeException e) {
                // Why: 칸 이름이 다르거나 처음 보는 값. 다시 해도 같은 결과라 FAILED로 빼고 로그로 원인을 본다
                log.error("상세 처리 실패: {} {}", disclosure.getRceptNo(), disclosure.getReportName(), e);
                detailWriter.mark(disclosure, DetailStatus.FAILED);
            }
        }

        if (done > 0) {
            log.info("상세 처리: {}건 완료", done);
        }
        return done;
    }
}
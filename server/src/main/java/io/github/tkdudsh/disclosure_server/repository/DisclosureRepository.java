package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;   // 2-6e
import io.github.tkdudsh.disclosure_server.entity.DetailStatus;
import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import io.github.tkdudsh.disclosure_server.entity.Grade;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;              // 2-6e
import org.springframework.data.repository.query.Param;

// 2-6e

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;                                          // 2-6e

// DisclosureRepository.java
// Why: PK(접수번호)로 이미 저장한 공시인지는 기본 제공 existsById()로 확인한다
public interface DisclosureRepository extends JpaRepository<Disclosure, String> {

    // Why: 처리기가 있는 서식의 대기 공시만 오래된 순으로 20건 꺼낸다
    //      처리기가 없는 서식(유상증자 등)은 대기로 남겨 두고, 다음 단계에서 처리기를 추가하면 그때 꺼낸다
    // Why: @EntityGraph로 회사를 같이 불러온다. 트랜잭션 밖에서 회사 정보를 꺼내다 LazyInitializationException이 나는 것을 막는다
    @EntityGraph(attributePaths = "company")
    List<Disclosure> findTop20ByDetailStatusAndReportNameInOrderByRceptNoAsc(
            DetailStatus detailStatus, Collection<String> reportNames);

    // 2-6e: 공시 번호로 그 공시에 연결된 사건을 찾는다. 증권신고서가 rpt_rcpn으로 원래 사건을 찾을 때 쓴다
    // Why: 원본이든 정정본이든 처리된 공시는 사건에 연결돼 있다. 공시가 없거나 사건이 없으면 빈 값이 나온다
    @Query("select d.event from Disclosure d where d.rceptNo = :rceptNo")
    Optional<CorporateEvent> findEventByRceptNo(@Param("rceptNo") String rceptNo);

    // 2-9: 앱 알림 대상. 내 종목의 최근 공시 중 노이즈가 아닌 것
    // Why: 회사와 사건을 같이 불러온다(join fetch). 공시마다 회사·사건을 따로 조회하면 쿼리가 수십 번 나간다
    @Query("""
            select d from Disclosure d
            join fetch d.company c
            left join fetch d.event
            where c.stockCode in :stockCodes
              and d.rceptDate >= :since
              and d.grade <> :noise
            """)
    List<Disclosure> findAlertTargets(@Param("stockCodes") Collection<String> stockCodes,
                                      @Param("since") LocalDate since,
                                      @Param("noise") Grade noise);

    // Why: Slice는 한 건을 더 읽어서 다음 페이지가 있는지 안다. 전체 개수를 세는 쿼리가 필요 없다
    // Why: 접수번호는 날짜 안에서의 순서를 가르는 기준이다. 순서가 고정돼야 페이지 사이에 겹치거나 빠지지 않는다
    @Query("""
            select d from Disclosure d
            join fetch d.company c
            where c.featured = true
              and d.grade <> :noise
            order by d.rceptDate desc, d.rceptNo desc
            """)
    Slice<Disclosure> findFeatured(@Param("noise") Grade noise, Pageable pageable);

    // Why: all 값 하나로 노이즈 포함 여부를 바꾼다. 거의 같은 쿼리를 두 벌 만들지 않는다
    @Query("""
            select d from Disclosure d
            join fetch d.company c
            where c.stockCode = :stockCode
              and d.rceptDate >= :since
              and (:all = true or d.grade <> :noise)
            order by d.rceptDate desc, d.rceptNo desc
            """)
    List<Disclosure> findByStock(@Param("stockCode") String stockCode,
                                 @Param("since") LocalDate since,
                                 @Param("all") boolean all,
                                 @Param("noise") Grade noise);

}
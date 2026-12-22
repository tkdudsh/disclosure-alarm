package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.EventStatus;   // 2-6e
import io.github.tkdudsh.disclosure_server.entity.EventType;     // 2-6e
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;           // 2-6e
import org.springframework.data.repository.query.Param;         // 2-6e

import java.time.LocalDateTime;                                  // 2-6e
import java.util.List;                                           // 2-6e
import java.util.Optional;

// CorporateEventRepository.java
public interface CorporateEventRepository extends JpaRepository<CorporateEvent, Long> {

    // Why: 새 공시가 오면 이름표로 사건 폴더를 찾는다. 없으면 Optional이 비어 있다
    Optional<CorporateEvent> findByGroupKey(String groupKey);

    // 2-6e: 정정 공시의 원래 사건 후보를 찾는다
    // Why: 정정본에는 원본 접수번호가 없다. 같은 회사·같은 종류·취소 아님·최근 6개월 안에 만든 사건으로 좁힌다
    // Why: 메서드 이름으로 만들면 너무 길어진다. 조건이 4개라 @Query로 직접 쓴다
    @Query("""
            select e from CorporateEvent e
            where e.company.corpCode = :corpCode
              and e.type = :type
              and e.status <> :cancelled
              and e.createdAt >= :since
            """)
    List<CorporateEvent> findOpenEvents(@Param("corpCode") String corpCode,
                                        @Param("type") EventType type,
                                        @Param("cancelled") EventStatus cancelled,
                                        @Param("since") LocalDateTime since);
}
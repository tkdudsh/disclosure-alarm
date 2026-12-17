package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// CorporateEventRepository.java
public interface CorporateEventRepository extends JpaRepository<CorporateEvent, Long> {
    // Why: 새 공시가 오면 이름표로 사건 폴더를 찾는다. 없으면 Optional이 비어 있다
    Optional<CorporateEvent> findByGroupKey(String groupKey);
}
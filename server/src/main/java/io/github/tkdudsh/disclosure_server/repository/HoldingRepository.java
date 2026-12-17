package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Holding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// HoldingRepository.java
public interface HoldingRepository extends JpaRepository<Holding, Long> {
    // Why: 공시가 오면 이 회사를 가진 사람을 모두 찾는다 (알림 대상)
    List<Holding> findByCompanyCorpCode(String corpCode);
}
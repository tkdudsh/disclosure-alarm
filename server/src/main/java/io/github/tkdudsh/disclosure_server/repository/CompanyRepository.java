package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company,String> {
    Optional<Company> findByStockCode(String stockCode);
    Optional<Company> findByCorpName(String corpName);

    List<Company> findTop20ByCorpNameContainingOrStockCodeStartingWithOrderByCorpNameAsc(
            String corpName, String stockCode);
}

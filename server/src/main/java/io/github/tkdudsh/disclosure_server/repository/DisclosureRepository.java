package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Disclosure;
import org.springframework.data.jpa.repository.JpaRepository;

// DisclosureRepository.java
// Why: PK(접수번호)로 이미 저장한 공시인지는 기본 제공 existsById()로 확인한다
public interface DisclosureRepository extends JpaRepository<Disclosure, String> { }
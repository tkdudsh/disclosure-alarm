package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// UserRepository.java
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);   // Why: 로그인할 때 이메일로 찾는다
    boolean existsByEmail(String email);        // Why: 가입할 때 이미 있는 이메일인지 확인한다
}
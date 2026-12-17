package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.DeviceToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// DeviceTokenRepository.java
public interface DeviceTokenRepository extends JpaRepository<DeviceToken, Long> {
    // Why: 푸시를 보낼 때 이 사람의 휴대폰을 전부 찾는다
    List<DeviceToken> findByUserId(Long userId);
}
package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Device;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    // Why: 같은 토큰이 다시 오면 새로 만들지 않고 갱신하려고 찾는다
    Optional<Device> findByPushToken(String pushToken);
}

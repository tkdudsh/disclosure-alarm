package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.DeviceStock;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeviceStockRepository extends JpaRepository<DeviceStock, DeviceStock.Key> {
}

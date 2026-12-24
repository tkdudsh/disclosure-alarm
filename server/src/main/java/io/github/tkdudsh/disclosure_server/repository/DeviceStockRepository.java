package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.DeviceStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DeviceStockRepository extends JpaRepository<DeviceStock, DeviceStock.Key> {

    // Why: 한 번의 DELETE로 지운다. 바로 실행돼야 같은 종목을 다시 넣어도 PK가 겹치지 않는다
    @Modifying(flushAutomatically = true)
    @Query("delete from DeviceStock s where s.deviceId = :deviceId")
    void deleteByDeviceId(@Param("deviceId") Long deviceId);
}

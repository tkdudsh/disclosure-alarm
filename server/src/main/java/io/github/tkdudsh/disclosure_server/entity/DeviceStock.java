package io.github.tkdudsh.disclosure_server.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;

// Why: 기기가 가진 종목 한 줄. (device_id, stock_code)가 PK라서 같은 종목이 두 번 들어가지 않는다
@Entity
@IdClass(DeviceStock.Key.class)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeviceStock {

    @Id
    private Long deviceId;

    // Why: company 표와 외래 키를 걸지 않는다. 앱에 남은 옛 종목코드 하나 때문에 기기 등록 전체가 실패하면 안 된다
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 6)
    private String stockCode;

    public DeviceStock(Long deviceId, String stockCode) {
        this.deviceId = deviceId;
        this.stockCode = stockCode;
    }

    // Why: 칸 두 개가 PK일 때 JPA는 그 두 값을 담는 클래스가 필요하다
    @NoArgsConstructor
    @EqualsAndHashCode
    public static class Key implements Serializable {
        private Long deviceId;
        private String stockCode;

        public Key(Long deviceId, String stockCode) {
            this.deviceId = deviceId;
            this.stockCode = stockCode;
        }
    }
}

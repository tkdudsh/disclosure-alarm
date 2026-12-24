package io.github.tkdudsh.disclosure_server.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

// Why: 보낸 알림의 기록. (device_id, kind, rcept_no)가 유일해서 서버를 다시 켜도 같은 알림을 두 번 보내지 않는다
@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"device_id", "kind", "rcept_no"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long deviceId;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 30, nullable = false)
    private PushKind kind;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 14, nullable = false)
    private String rceptNo;

    @Column(nullable = false)
    private LocalDateTime sentAt;

    public NotificationLog(Long deviceId, PushKind kind, String rceptNo, LocalDateTime sentAt) {
        this.deviceId = deviceId;
        this.kind = kind;
        this.rceptNo = rceptNo;
        this.sentAt = sentAt;
    }
}

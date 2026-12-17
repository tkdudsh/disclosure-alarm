package io.github.tkdudsh.disclosure_server.entity;

// Why: @Entity, @Id, @Column 등 JPA 어노테이션이 많아서 한 줄로 가져온다
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationSetting {

    @Id
    private Long userId;           // Why: 사용자 한 명당 한 줄이라 user_id가 곧 PK다

    @MapsId                        // Why: 위 userId 값을 아래 user의 id로 채운다. PK와 FK가 같은 칸
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private boolean pushRisk;

    @Column(nullable = false)
    private boolean pushDecision;

    @Column(nullable = false)
    private boolean pushInfo;

    @Column(nullable = false)
    private boolean emailEnabled;
}
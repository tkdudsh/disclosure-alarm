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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DeviceToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;             // Why: 한 사람이 휴대폰을 여러 대 쓸 수 있어서 N:1

    @Column(length = 255, nullable = false)
    private String token;          // Expo 푸시 토큰

    @Column(length = 10, nullable = false)
    private String platform;       // android, ios

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
}
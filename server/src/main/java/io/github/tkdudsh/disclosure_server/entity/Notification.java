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
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Why: 어떤 사건·공시·일정 때문에 보낸 알림인지. 종류에 따라 셋 중 일부만 채워져서 모두 NULL 허용
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")
    private CorporateEvent event;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rcept_no")
    private Disclosure disclosure;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private EventSchedule schedule;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 30, nullable = false)
    private NotificationKind kind;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20, nullable = false)
    private Grade grade;

    @Column(length = 200, nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)  // Why: 테이블이 TEXT라고 알려 준다. 안 적으면 VARCHAR(255)로 본다
    private String body;           // Why: 보낸 순간의 문구를 그대로 남긴다 (반정규화)

    private Integer quantitySnapshot;  // Why: 계산에 쓴 그때 수량. 나중에 보유 수량이 바뀌어도 그대로

    @Column(length = 120, nullable = false)
    private String dedupKey;       // Why: (user_id, dedup_key) 유니크로 같은 알림이 두 번 저장되지 않는다

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20, nullable = false)
    private NotificationStatus status;

    @Column(nullable = false)
    private int retryCount;

    private LocalDateTime sentAt;
    private LocalDateTime readAt;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
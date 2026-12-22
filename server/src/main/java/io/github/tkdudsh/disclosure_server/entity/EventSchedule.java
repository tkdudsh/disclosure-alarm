package io.github.tkdudsh.disclosure_server.entity;

// Why: @Entity, @Id, @Column 등 JPA 어노테이션이 많아서 한 줄로 가져온다
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class EventSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private CorporateEvent event;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 30, nullable = false)
    private ScheduleKind kind;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate endDate;       // Why: 하루짜리 일정은 끝 날짜가 없어서 NULL

    @Column(nullable = false)
    private boolean actionRequired;  // Why: true면 시작일·D-1·당일, false면 당일에만 알린다

    @Column(nullable = false)
    private boolean computed;        // Why: 우리가 계산한 날짜(매수 마감일 등)는 "이론값"으로 표시한다

    @Builder
    private EventSchedule(CorporateEvent event, ScheduleKind kind, LocalDate startDate,
                          LocalDate endDate, boolean actionRequired, boolean computed) {
        this.event = event;
        this.kind = kind;
        this.startDate = startDate;
        this.endDate = endDate;
        this.actionRequired = actionRequired;
        this.computed = computed;
    }

    // 2-6e: 정정 공시로 날짜가 바뀌면 같은 일정의 날짜만 고친다
    // Why: 새 일정을 하나 더 만들면 같은 기준일 알림이 두 번 간다. 종류(kind)별로 하나만 둔다
    // Why: 사건·종류는 그대로 둔다. "같은 일정인데 날짜가 바뀌었다"는 뜻이다
    public void updateDates(LocalDate startDate, LocalDate endDate, boolean actionRequired) {
        this.startDate = startDate;
        this.endDate = endDate;
        this.actionRequired = actionRequired;
    }
}
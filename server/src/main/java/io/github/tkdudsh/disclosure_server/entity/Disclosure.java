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
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Disclosure {

    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 14)
    private String rceptNo;          // Why: DART 접수번호가 곧 PK. 같은 공시는 두 번 저장되지 않는다

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corp_code", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id")  // Why: 노이즈·안내 공시는 사건이 없을 수 있어서 NULL을 허용한다
    private CorporateEvent event;

    @Column(length = 300, nullable = false)
    private String reportName;       // 접두어·공백을 뗀 제목 (분류용)

    @Column(length = 300, nullable = false)
    private String reportNameRaw;    // DART 제목 원문

    @Column(length = 300)
    private String reason;           // 괄호 속 사유

    @Column(length = 100)
    private String filerName;        // 제출인

    @Column(nullable = false)
    private LocalDate rceptDate;     // Why: DART는 날짜만 준다 (시각 없음)

    @Column(nullable = false)
    private LocalDateTime detectedAt; // Why: 시각은 우리 서버가 처음 본 순간으로 남긴다

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20, nullable = false)
    private Grade grade;

    // (필드: grade 아래에 추가)
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 10)
    private DetailStatus detailStatus;   // Why: null = 상세가 필요 없는 공시

    // (생성자: 2-5에서 만든 @Builder 생성자의 매개변수 끝에 DetailStatus detailStatus 추가, 본문에 한 줄 추가)
    @Builder
    private Disclosure(String rceptNo, Company company, String reportName, String reportNameRaw,
                       String reason, String filerName, LocalDate rceptDate, LocalDateTime detectedAt,
                       Grade grade, boolean isCorrection, String rm, DetailStatus detailStatus) {
        this.rceptNo = rceptNo;
        this.company = company;
        this.reportName = reportName;
        this.reportNameRaw = reportNameRaw;
        this.reason = reason;
        this.filerName = filerName;
        this.rceptDate = rceptDate;
        this.detectedAt = detectedAt;
        this.grade = grade;
        this.isCorrection = isCorrection;
        this.rm = rm;
        this.detailStatus = detailStatus;
    }

    // Why: 상세 처리 결과를 한 번에 반영한다. 등급 확정 + 사건 연결 + 완료 표시
    public void finishDetail(Grade grade, CorporateEvent event) {
        this.grade = grade;
        this.event = event;
        this.detailStatus = DetailStatus.DONE;
    }

    // Why: 처리할 수 없었을 때(NO_DATA, FAILED) 상태만 바꾼다
    public void markDetail(DetailStatus status) {
        this.detailStatus = status;
    }


    @Column(nullable = false)
    private boolean isCorrection;    // 정정 공시 여부 → is_correction 칸

    @Column(length = 20)
    private String rm;               // DART 비고

    // Why: 칸이 11개라 생성자에 순서대로 넣으면 헷갈린다. 빌더는 칸 이름을 적으며 넣는다
    @Builder
    private Disclosure(String rceptNo, Company company, String reportName, String reportNameRaw,
                       String reason, String filerName, LocalDate rceptDate, LocalDateTime detectedAt,
                       Grade grade, boolean isCorrection, String rm) {
        this.rceptNo = rceptNo;
        this.company = company;
        this.reportName = reportName;
        this.reportNameRaw = reportNameRaw;
        this.reason = reason;
        this.filerName = filerName;
        this.rceptDate = rceptDate;
        this.detectedAt = detectedAt;
        this.grade = grade;
        this.isCorrection = isCorrection;
        this.rm = rm;
    }
}
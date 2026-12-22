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

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CorporateEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)  // Why: id는 MySQL의 AUTO_INCREMENT가 정한다
    private Long id;

    // Why: DB에는 corp_code 글자만 있지만, 자바에서는 Company 객체로 다룬다
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "corp_code", nullable = false)
    private Company company;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)  // Why: Hibernate는 MySQL에서 enum을 ENUM 타입으로 기대한다. 우리 칸은 VARCHAR라고 알려 준다
    @Column(length = 30, nullable = false)
    private EventType type;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20, nullable = false)
    private Grade grade;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 20, nullable = false)
    private EventStatus status;

    @Column(length = 80, nullable = false)
    private String groupKey;         // Why: 같은 사건의 공시를 찾아 묶는 이름표

    @Column(precision = 15, scale = 7)  // Why: DECIMAL(15,7). BigDecimal은 0.3887386 같은 비율을 오차 없이 담는다
    private BigDecimal ratio;

    private Long unitPrice;          // Why: 원 단위 금액은 소수가 없어서 Long(BIGINT)으로 충분하다
    private Long newShares;
    private Long prevShares;

    @JdbcTypeCode(SqlTypes.JSON)     // Why: 상세 API 응답 원본을 JSON 칸에 통째로 저장한다
    private String rawJson;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)  // Why: 만든 시각은 처음 저장할 때만 들어가고 다시 바뀌지 않는다
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Why: 증권신고서에서 알게 된 발행가를 붙인다. 아직 예정가라 상태는 PLANNED 그대로
    public void updateOfferingPrice(Long unitPrice) {
        this.unitPrice = unitPrice;
    }

    // 2-6e: 정정 공시의 내용으로 원래 사건을 고친다
    // Why: 이름표(groupKey)·회사·종류는 그대로 둔다. 같은 사건이라는 뜻이다
    // Why: 등급은 정정 내용으로 다시 정한다 (예: 배정 방식이 바뀌면 등급도 바뀐다)
    // Why: 값이 없는(null) 칸은 덮어쓰지 않는다. 증권신고서가 붙인 발행가를 유상증자 정정이 지우면 안 된다
    public void applyCorrection(CorporateEvent corrected) {
        this.grade = corrected.grade;
        this.status = corrected.status;
        if (corrected.ratio != null) this.ratio = corrected.ratio;
        if (corrected.unitPrice != null) this.unitPrice = corrected.unitPrice;
        if (corrected.newShares != null) this.newShares = corrected.newShares;
        if (corrected.prevShares != null) this.prevShares = corrected.prevShares;
        this.rawJson = corrected.rawJson;   // Why: 원본 JSON은 최신 정정본으로 바꾼다
    }

    // Why: 처리기가 사건을 만든다. id·만든 시각은 DB와 Hibernate가 채우므로 받지 않는다
    @Builder
    private CorporateEvent(Company company, EventType type, Grade grade, EventStatus status,
                           String groupKey, BigDecimal ratio, Long unitPrice,
                           Long newShares, Long prevShares, String rawJson) {
        this.company = company;
        this.type = type;
        this.grade = grade;
        this.status = status;
        this.groupKey = groupKey;
        this.ratio = ratio;
        this.unitPrice = unitPrice;
        this.newShares = newShares;
        this.prevShares = prevShares;
        this.rawJson = rawJson;
    }
}
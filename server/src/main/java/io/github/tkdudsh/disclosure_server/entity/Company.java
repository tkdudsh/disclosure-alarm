package io.github.tkdudsh.disclosure_server.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Company {
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 8)
    private String corpCode;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 6, nullable = false)   // ← 100이 아니라 6
    private String stockCode;

    @Column(length = 100, nullable = false)
    private String corpName;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(length = 1, nullable = false)
    private String market;

    @Column(nullable = false)
    private boolean featured;   // Why: 앱 첫 화면에 보여 줄 주요 기업 표시. 기본은 false이고 SQL로만 켠다

    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    // Why: 새 회사를 저장할 때 쓰는 생성자. setter 대신 생성자로 한 번에 채운다
    public Company(String corpCode, String stockCode, String corpName, String market) {
        this.corpCode = corpCode;
        this.stockCode = stockCode;
        this.corpName = corpName;
        this.market = market;
    }

    /** 이름이나 종목코드가 바뀌었으면 고치고 true를 돌려준다 */
    public boolean updateInfo(String stockCode, String corpName) {
        if (this.stockCode.equals(stockCode) && this.corpName.equals(corpName)) {
            return false;   // Why: 바뀐 게 없으면 저장하지 않아서 updatedAt도 그대로 남는다
        }
        this.stockCode = stockCode;
        this.corpName = corpName;
        return true;
    }
}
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


@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MarketHoliday {

    @Id
    private LocalDate holidayDate;   // Why: 날짜가 곧 PK. 같은 날짜를 두 번 넣을 수 없다

    @Column(length = 50, nullable = false)
    private String name;
}
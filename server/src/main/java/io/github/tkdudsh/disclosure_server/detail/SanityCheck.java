package io.github.tkdudsh.disclosure_server.detail;

import java.math.BigDecimal;
import java.time.LocalDate;

// 2-6g: 모양은 맞는데 엉뚱한 칸을 읽은 경우를 잡는다
final class SanityCheck {

    private SanityCheck() {
    }

    // Why: 가격·배당금이 0 이하면 다른 칸을 읽은 것이다
    static long positive(Long amount, String what) {
        if (amount == null || amount <= 0) {
            throw new IllegalStateException(what + "이(가) 0 이하: " + amount);
        }
        return amount;
    }
    // 2-6g: 주식배당의 1주당 배당주식수(0.03)처럼 소수인 값용
    static BigDecimal positive(BigDecimal amount, String what) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalStateException(what + "이(가) 0 이하: " + amount);
        }
        return amount;
    }

    // Why: 결산배당은 기준일이 공시일보다 앞설 수 있다. 그래서 앞뒤 1년으로 본다
    static LocalDate nearFiling(LocalDate date, LocalDate filedOn, String what) {
        if (date == null
                || date.isBefore(filedOn.minusYears(1))
                || date.isAfter(filedOn.plusYears(1))) {
            throw new IllegalStateException(what + "이(가) 공시일(" + filedOn + ") 앞뒤 1년 밖: " + date);
        }
        return date;
    }
}
package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.MarketHoliday;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

// MarketHolidayRepository.java
public interface MarketHolidayRepository extends JpaRepository<MarketHoliday, LocalDate> { }
package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.CorporateEvent;
import io.github.tkdudsh.disclosure_server.entity.EventSchedule;
import io.github.tkdudsh.disclosure_server.entity.ScheduleKind;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// EventScheduleRepository.java
public interface EventScheduleRepository extends JpaRepository<EventSchedule, Long> {
    // Why: 정정 공시가 오면 같은 사건·같은 종류의 일정을 찾아서 고친다
    Optional<EventSchedule> findByEventAndKind(CorporateEvent event, ScheduleKind kind);
}
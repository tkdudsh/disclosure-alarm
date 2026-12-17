package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

// NotificationRepository.java
public interface NotificationRepository extends JpaRepository<Notification, Long> { }
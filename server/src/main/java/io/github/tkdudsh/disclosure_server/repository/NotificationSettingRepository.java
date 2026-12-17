package io.github.tkdudsh.disclosure_server.repository;

import io.github.tkdudsh.disclosure_server.entity.NotificationSetting;
import org.springframework.data.jpa.repository.JpaRepository;

// NotificationSettingRepository.java
// Why: PK가 user_id라서 findById(userId)가 곧 "이 사람의 설정"이다
public interface NotificationSettingRepository extends JpaRepository<NotificationSetting, Long> { }
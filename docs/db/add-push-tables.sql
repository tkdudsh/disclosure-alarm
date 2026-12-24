-- 푸시 알림용 표 3개를 만든다. 한 번만 실행한다.
USE disclosure;

-- ===== 푸시 알림 (로그인 없이 기기 기준) =====

CREATE TABLE device (
  id                     BIGINT       NOT NULL AUTO_INCREMENT,
  -- Why: Expo 토큰은 대소문자가 다르면 다른 기기다. 기본 정렬 규칙은 대소문자를 같게 봐서 _bin을 쓴다
  push_token             VARCHAR(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  platform               VARCHAR(10)  NOT NULL,
  deadline_alerts        BOOLEAN      NOT NULL,
  notify_day_before      BOOLEAN      NOT NULL,
  notify_day_of          BOOLEAN      NOT NULL,
  new_disclosure_alerts  BOOLEAN      NOT NULL,
  created_at             DATETIME     NOT NULL,
  updated_at             DATETIME     NOT NULL,
  last_seen_at           DATETIME     NOT NULL,
  disabled_at            DATETIME     NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_device_push_token (push_token)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE device_stock (
  device_id   BIGINT  NOT NULL,
  stock_code  CHAR(6) NOT NULL,
  PRIMARY KEY (device_id, stock_code),
  -- Why: "이 종목을 가진 기기"를 빨리 찾는다
  KEY idx_device_stock_code (stock_code),
  -- Why: 기기를 지우면 그 기기의 종목도 함께 지운다
  CONSTRAINT fk_device_stock_device FOREIGN KEY (device_id) REFERENCES device (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE notification_log (
  id         BIGINT      NOT NULL AUTO_INCREMENT,
  device_id  BIGINT      NOT NULL,
  kind       VARCHAR(30) NOT NULL,
  rcept_no   CHAR(14)    NOT NULL,
  sent_at    DATETIME    NOT NULL,
  PRIMARY KEY (id),
  -- Why: 같은 기기에 같은 알림이 두 번 기록되지 않게 DB가 막는다
  UNIQUE KEY uk_notification_log (device_id, kind, rcept_no),
  CONSTRAINT fk_notification_log_device FOREIGN KEY (device_id) REFERENCES device (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

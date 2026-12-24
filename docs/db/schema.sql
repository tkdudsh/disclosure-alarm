create database disclosure default character set utf8mb4;

show databases;

use disclosure;

-- Why: 어느 DB에 만들지 먼저 정한다. 0단계에서 만든 disclosure DB다
USE disclosure;

-- ===== DART 데이터 =====

-- Why: 다른 DART 테이블이 모두 회사를 가리키므로 가장 먼저 만든다
CREATE TABLE company (
  corp_code   CHAR(8)      NOT NULL,
  stock_code  CHAR(6)      NOT NULL,
  corp_name   VARCHAR(100) NOT NULL,
  market      CHAR(1)      NOT NULL,
  -- Why: 주요 기업 공시만 모아 보여 주려고 표시한다. 동기화로 새로 들어온 회사는 자동으로 FALSE다
  featured    BOOLEAN      NOT NULL DEFAULT FALSE,
  updated_at  DATETIME     NOT NULL,
  PRIMARY KEY (corp_code),
  UNIQUE KEY uk_company_stock_code (stock_code),
  -- Why: 종목 검색 자동완성이 회사 이름으로 찾는다
  KEY idx_company_corp_name (corp_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE corporate_event (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  corp_code    CHAR(8)       NOT NULL,
  type         VARCHAR(30)   NOT NULL,
  grade        VARCHAR(20)   NOT NULL,
  status       VARCHAR(20)   NOT NULL,
  group_key    VARCHAR(80)   NOT NULL,
  -- Why: 0.3887386 같은 비율을 오차 없이 저장한다 (소수점 아래 7자리)
  ratio        DECIMAL(15,7) NULL,
  unit_price   BIGINT        NULL,
  new_shares   BIGINT        NULL,
  prev_shares  BIGINT        NULL,
  raw_json     JSON          NULL,
  created_at   DATETIME      NOT NULL,
  updated_at   DATETIME      NOT NULL,
  PRIMARY KEY (id),
  -- Why: 공시가 어떤 순서로 와도 같은 사건은 한 줄로 모인다
  UNIQUE KEY uk_event_group_key (group_key),
  CONSTRAINT fk_event_company FOREIGN KEY (corp_code) REFERENCES company (corp_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE disclosure (
  rcept_no         CHAR(14)     NOT NULL,
  corp_code        CHAR(8)      NOT NULL,
  event_id         BIGINT       NULL,
  report_name      VARCHAR(300) NOT NULL,
  report_name_raw  VARCHAR(300) NOT NULL,
  reason           VARCHAR(300) NULL,
  filer_name       VARCHAR(100) NULL,
  rcept_date       DATE         NOT NULL,
  detected_at      DATETIME     NOT NULL,
  grade            VARCHAR(20)  NOT NULL,
  is_correction    BOOLEAN      NOT NULL DEFAULT FALSE,
  rm               VARCHAR(20)  NULL,
      detail_status VARCHAR(10) NULL,
  -- Why: 접수번호가 PK라서 같은 공시를 두 번 저장하려 하면 DB가 거부한다
  PRIMARY KEY (rcept_no),
  KEY idx_disclosure_corp_date (corp_code, rcept_date),
  KEY idx_disclosure_date (rcept_date),
  CONSTRAINT fk_disclosure_company FOREIGN KEY (corp_code) REFERENCES company (corp_code),
  -- Why: 사건이 지워져도 공시는 DART 원본 기록이라 남기고 연결만 끊는다
  CONSTRAINT fk_disclosure_event FOREIGN KEY (event_id) REFERENCES corporate_event (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE event_schedule (
  id               BIGINT      NOT NULL AUTO_INCREMENT,
  event_id         BIGINT      NOT NULL,
  kind             VARCHAR(30) NOT NULL,
  start_date       DATE        NOT NULL,
  end_date         DATE        NULL,
  action_required  BOOLEAN     NOT NULL,
  computed         BOOLEAN     NOT NULL DEFAULT FALSE,
  PRIMARY KEY (id),
  -- Why: 정정 공시가 와도 같은 사건의 같은 일정은 한 줄만 남고 그 줄을 고친다
  UNIQUE KEY uk_schedule_event_kind (event_id, kind),
  -- Why: 매일 아침 "오늘·내일 시작하거나 끝나는 일정"을 찾는다
  KEY idx_schedule_start (start_date),
  KEY idx_schedule_end (end_date),
  CONSTRAINT fk_schedule_event FOREIGN KEY (event_id) REFERENCES corporate_event (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Why: 다른 테이블과 관계가 없어서 아무 때나 만들어도 된다
CREATE TABLE market_holiday (
  holiday_date  DATE        NOT NULL,
  name          VARCHAR(50) NOT NULL,
  PRIMARY KEY (holiday_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ===== 사용자 데이터 =====

CREATE TABLE users (
  id             BIGINT       NOT NULL AUTO_INCREMENT,
  email          VARCHAR(255) NOT NULL,
  -- Why: 비밀번호 원문이 아니라 암호화한 값만 저장한다
  password_hash  VARCHAR(100) NOT NULL,
  created_at     DATETIME     NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE holding (
  id          BIGINT   NOT NULL AUTO_INCREMENT,
  user_id     BIGINT   NOT NULL,
  corp_code   CHAR(8)  NOT NULL,
  -- Why: 수량 없이 종목만 등록해도 알림은 받을 수 있게 NULL을 허용한다
  quantity    INT      NULL,
  created_at  DATETIME NOT NULL,
  updated_at  DATETIME NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_holding_user_corp (user_id, corp_code),
  -- Why: 탈퇴하면 그 사람의 보유 종목도 함께 지운다
  CONSTRAINT fk_holding_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_holding_company FOREIGN KEY (corp_code) REFERENCES company (corp_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE notification (
  id                 BIGINT       NOT NULL AUTO_INCREMENT,
  user_id            BIGINT       NOT NULL,
  event_id           BIGINT       NULL,
  rcept_no           CHAR(14)     NULL,
  schedule_id        BIGINT       NULL,
  kind               VARCHAR(30)  NOT NULL,
  grade              VARCHAR(20)  NOT NULL,
  title              VARCHAR(200) NOT NULL,
  body               TEXT         NOT NULL,
  quantity_snapshot  INT          NULL,
  dedup_key          VARCHAR(120) NOT NULL,
  status             VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
  retry_count        INT          NOT NULL DEFAULT 0,
  sent_at            DATETIME     NULL,
  read_at            DATETIME     NULL,
  created_at         DATETIME     NOT NULL,
  PRIMARY KEY (id),
  -- Why: 스케줄러가 두 번 돌아도 같은 사람에게 같은 알림은 한 번만 저장된다
  UNIQUE KEY uk_notification_dedup (user_id, dedup_key),
  KEY idx_notification_user_created (user_id, created_at),
  KEY idx_notification_status (status),
  CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
  CONSTRAINT fk_notification_event FOREIGN KEY (event_id) REFERENCES corporate_event (id) ON DELETE SET NULL,
  CONSTRAINT fk_notification_disclosure FOREIGN KEY (rcept_no) REFERENCES disclosure (rcept_no) ON DELETE SET NULL,
  CONSTRAINT fk_notification_schedule FOREIGN KEY (schedule_id) REFERENCES event_schedule (id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE notification_setting (
  -- Why: 사용자 한 명당 한 줄이라 user_id가 곧 PK다
  user_id        BIGINT  NOT NULL,
  push_risk      BOOLEAN NOT NULL DEFAULT TRUE,
  push_decision  BOOLEAN NOT NULL DEFAULT TRUE,
  push_info      BOOLEAN NOT NULL DEFAULT FALSE,
  email_enabled  BOOLEAN NOT NULL DEFAULT FALSE,
  PRIMARY KEY (user_id),
  CONSTRAINT fk_setting_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE device_token (
  id          BIGINT       NOT NULL AUTO_INCREMENT,
  user_id     BIGINT       NOT NULL,
  token       VARCHAR(255) NOT NULL,
  platform    VARCHAR(10)  NOT NULL,
  updated_at  DATETIME     NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_device_token (token),
  CONSTRAINT fk_device_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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

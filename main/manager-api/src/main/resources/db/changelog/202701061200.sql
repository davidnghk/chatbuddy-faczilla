-- ============================================================
-- ChatBuddy v0.6.0 M2: Agent Client Context Tables
-- Feature flag: cb.feature.context (default: false)
-- 4 new tables + feature flag
-- ============================================================

-- cb_agent_case: Agent <-> Case binding (1:1 per agent)
CREATE TABLE IF NOT EXISTS `cb_agent_case` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `agent_id` VARCHAR(64) NOT NULL COMMENT 'Agent ID (FK to ai_agent.id)',
    `case_id` VARCHAR(64) NOT NULL COMMENT 'External case ID from GuidePro (W-0631)',
    `client_context_id` BIGINT DEFAULT NULL COMMENT 'FK to cb_client_context.id',
    `status` VARCHAR(20) NOT NULL DEFAULT 'active' COMMENT 'active|inactive|suspended',
    `bound_by` VARCHAR(64) DEFAULT NULL COMMENT 'User who bound this case',
    `bound_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `unbind_reason` VARCHAR(200) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_agent_case` (`agent_id`, `is_deleted`),
    KEY `idx_case_id` (`case_id`),
    KEY `idx_client_context_id` (`client_context_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Agent-Case binding (1:1 per agent)';

-- cb_client_context: Versioned client context JSON (one active per case)
CREATE TABLE IF NOT EXISTS `cb_client_context` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `case_id` VARCHAR(64) NOT NULL COMMENT 'External case ID (FK from cb_agent_case)',
    `version` INT NOT NULL DEFAULT 1 COMMENT 'Version number (incremented on update)',
    `data` JSON NOT NULL COMMENT 'Client context data (fields with sensitivity markers)',
    `consent_status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending|active|expired|revoked',
    `consent_given_at` DATETIME DEFAULT NULL COMMENT 'When consent was given',
    `consent_expires_at` DATETIME DEFAULT NULL COMMENT 'When consent expires',
    `consent_revoked_at` DATETIME DEFAULT NULL COMMENT 'When consent was revoked',
    `last_synced_at` DATETIME DEFAULT NULL COMMENT 'Last sync from GuidePro',
    `created_by` VARCHAR(64) DEFAULT NULL,
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_case_version` (`case_id`, `version`),
    KEY `idx_consent_status` (`consent_status`),
    KEY `idx_consent_expires` (`consent_expires_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Versioned client context (JSON with sensitivity)';

-- cb_context_access: Audit log of context projection requests (no PII, only hashed IDs)
CREATE TABLE IF NOT EXISTS `cb_context_access` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `agent_id_hash` VARCHAR(64) NOT NULL COMMENT 'SHA256(agent_id) - never raw agent_id',
    `case_id_hash` VARCHAR(64) NOT NULL COMMENT 'SHA256(case_id) - never raw case_id',
    `context_version` INT NOT NULL COMMENT 'Version of context projected',
    `projection_token_count` INT NOT NULL COMMENT 'Tokens in projection (<=400)',
    `consent_status` VARCHAR(20) NOT NULL COMMENT 'Consent status at time of projection',
    `result` VARCHAR(20) NOT NULL COMMENT 'success|skipped_no_consent|skipped_expired|error',
    `error_code` VARCHAR(40) DEFAULT NULL COMMENT 'Error code if result=error',
    `latency_ms` INT DEFAULT NULL COMMENT 'Projection latency in milliseconds',
    `session_id` VARCHAR(64) DEFAULT NULL COMMENT 'Session ID (for tracing)',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_agent_time` (`agent_id_hash`, `create_time`),
    KEY `idx_case_time` (`case_id_hash`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Context projection audit log (hashed IDs only)';

-- cb_notify_recipient: Notification recipient configuration (M3 placeholder)
CREATE TABLE IF NOT EXISTS `cb_notify_recipient` (
    `id` BIGINT NOT NULL AUTO_INCREMENT,
    `case_id` VARCHAR(64) NOT NULL COMMENT 'External case ID',
    `recipient_type` VARCHAR(20) NOT NULL COMMENT 'guardian|caregiver|social_worker',
    `channel` VARCHAR(20) NOT NULL COMMENT 'sms|whatsapp|email|push',
    `contact_hash` VARCHAR(64) NOT NULL COMMENT 'SHA256(contact) - never raw phone/email',
    `consent_status` VARCHAR(20) NOT NULL DEFAULT 'pending' COMMENT 'pending|active|revoked',
    `quiet_hours_start` VARCHAR(5) DEFAULT '22:00' COMMENT 'Quiet hours start (HKT)',
    `quiet_hours_end` VARCHAR(5) DEFAULT '08:00' COMMENT 'Quiet hours end (HKT)',
    `rate_limit_per_day` INT DEFAULT 3 COMMENT 'Max notifications per day',
    `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `is_deleted` TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_case_type` (`case_id`, `recipient_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Notification recipient config (M3 placeholder)';

-- ============================================================
-- Feature flag: cb.feature.context (default: false)
-- ============================================================
INSERT INTO `sys_params` (`param_name`, `param_value`, `param_key`)
SELECT 'cb_feature_context', 'false', 'cb.feature.context'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `sys_params` WHERE `param_name` = 'cb_feature_context'
);
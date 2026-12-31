-- ChatBuddy Agent Knowledge Base tables (M1: RAG + LLM Wiki)
-- New tables only, with INFORMATION_SCHEMA checks for idempotency

-- cb_knowledge_feature: Feature flag for knowledge base integration
SET @param_exists = (SELECT COUNT(*) FROM sys_params WHERE param_code = 'cb.feature.knowledge');
SET @sql = IF(@param_exists = 0, '
INSERT INTO sys_params (id, param_code, param_value, value_type, param_type, remark, creator, create_date, updater, update_date)
VALUES (202701051200, ''cb.feature.knowledge'', ''false'', ''boolean'', 1, ''Enable ChatBuddy Agent Knowledge Base feature (M1)'', NULL, NULL, NULL, NULL)
', 'SELECT ''Feature flag cb.feature.knowledge already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- cb_wiki_space: Wiki spaces for organizing knowledge pages
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cb_wiki_space');
SET @sql = IF(@table_exists = 0, '
CREATE TABLE `cb_wiki_space` (
  `id` VARCHAR(36) NOT NULL COMMENT ''Space ID'',
  `name` VARCHAR(128) NOT NULL COMMENT ''Space name'',
  `description` TEXT NULL COMMENT ''Space description'',
  `org_id` VARCHAR(64) NULL COMMENT ''Organization ID'',
  `lang` VARCHAR(16) NOT NULL DEFAULT ''zh-HK'' COMMENT ''Default language'',
  `status` VARCHAR(16) NOT NULL DEFAULT ''active'' COMMENT ''Status: active/archived'',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''Created timestamp'',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''Updated timestamp'',
  PRIMARY KEY (`id`),
  KEY `idx_org_status` (`org_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT=''Wiki spaces for agent knowledge''
', 'SELECT ''Table cb_wiki_space already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- cb_wiki_page: Individual wiki pages with versioning and approval workflow
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cb_wiki_page');
SET @sql = IF(@table_exists = 0, '
CREATE TABLE `cb_wiki_page` (
  `id` VARCHAR(36) NOT NULL COMMENT ''Page ID'',
  `space_id` VARCHAR(36) NOT NULL COMMENT ''Space ID'',
  `slug` VARCHAR(128) NOT NULL COMMENT ''URL slug'',
  `title` VARCHAR(256) NOT NULL COMMENT ''Page title'',
  `body_md` MEDIUMTEXT NULL COMMENT ''Markdown content (current version)'',
  `tags` JSON NULL COMMENT ''Tags array'',
  `audience` JSON NULL COMMENT ''Audience: roles, phases, languages'',
  `status` ENUM(''draft'',''in_review'',''approved'',''retired'') NOT NULL DEFAULT ''draft'' COMMENT ''Approval status'',
  `current_version` INT NOT NULL DEFAULT 0 COMMENT ''Current version number'',
  `effective_from` DATETIME NULL COMMENT ''Effective date'',
  `review_due_at` DATETIME NULL COMMENT ''Review due date'',
  `owner_id` BIGINT NULL COMMENT ''Owner user ID'',
  `approved_by` BIGINT NULL COMMENT ''Approved by user ID'',
  `approved_at` DATETIME NULL COMMENT ''Approved timestamp'',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''Created timestamp'',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''Updated timestamp'',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_space_slug` (`space_id`, `slug`),
  KEY `idx_status` (`status`),
  KEY `idx_owner` (`owner_id`),
  KEY `idx_review_due` (`review_due_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT=''Wiki pages with versioning''
', 'SELECT ''Table cb_wiki_page already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- cb_wiki_page_ver: Page version history
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cb_wiki_page_ver');
SET @sql = IF(@table_exists = 0, '
CREATE TABLE `cb_wiki_page_ver` (
  `page_id` VARCHAR(36) NOT NULL COMMENT ''Page ID'',
  `version` INT NOT NULL COMMENT ''Version number'',
  `body_md` MEDIUMTEXT NOT NULL COMMENT ''Markdown content'',
  `status` ENUM(''draft'',''in_review'',''approved'',''retired'') NOT NULL COMMENT ''Status at this version'',
  `author_id` BIGINT NOT NULL COMMENT ''Author user ID'',
  `diff_summary` TEXT NULL COMMENT ''Summary of changes'',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''Created timestamp'',
  PRIMARY KEY (`page_id`, `version`),
  KEY `idx_page_status` (`page_id`, `status`),
  KEY `idx_author` (`author_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT=''Wiki page version history''
', 'SELECT ''Table cb_wiki_page_ver already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- cb_agent_knowledge: Agent/template knowledge bindings (RAG datasets + wiki spaces/pages)
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cb_agent_knowledge');
SET @sql = IF(@table_exists = 0, '
CREATE TABLE `cb_agent_knowledge` (
  `id` VARCHAR(36) NOT NULL COMMENT ''Binding ID'',
  `agent_id` VARCHAR(36) NULL COMMENT ''Agent ID (NULL if template binding)'',
  `template_id` VARCHAR(36) NULL COMMENT ''Template ID (NULL if agent-specific)'',
  `source_type` ENUM(''rag_dataset'',''wiki_space'',''wiki_page'') NOT NULL COMMENT ''Knowledge source type'',
  `source_id` VARCHAR(128) NOT NULL COMMENT ''Source ID (dataset_id, space_id, or page_id)'',
  `top_k` INT NOT NULL DEFAULT 4 COMMENT ''Top-k retrieval count (max 4)'',
  `min_score` DECIMAL(3,2) NOT NULL DEFAULT 0.62 COMMENT ''Minimum relevance score'',
  `always_inject` TINYINT(1) NOT NULL DEFAULT 0 COMMENT ''Always inject (pinned): 0=no, 1=yes'',
  `priority` INT NOT NULL DEFAULT 0 COMMENT ''Priority for ordering (higher = first)'',
  `enabled` TINYINT(1) NOT NULL DEFAULT 1 COMMENT ''Enabled: 0=no, 1=yes'',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''Created timestamp'',
  `updated_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT ''Updated timestamp'',
  PRIMARY KEY (`id`),
  KEY `idx_agent_enabled` (`agent_id`, `enabled`),
  KEY `idx_template_enabled` (`template_id`, `enabled`),
  KEY `idx_source` (`source_type`, `source_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT=''Agent/template knowledge bindings''
', 'SELECT ''Table cb_agent_knowledge already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- cb_knowledge_trace: Retrieval and injection trace for auditing
SET @table_exists = (SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'cb_knowledge_trace');
SET @sql = IF(@table_exists = 0, '
CREATE TABLE `cb_knowledge_trace` (
  `id` VARCHAR(36) NOT NULL COMMENT ''Trace ID'',
  `session_id` VARCHAR(64) NOT NULL COMMENT ''Session ID'',
  `agent_id` VARCHAR(36) NOT NULL COMMENT ''Agent ID'',
  `turn_no` INT NOT NULL COMMENT ''Turn number'',
  `query` TEXT NOT NULL COMMENT ''Retrieval query'',
  `strategy` VARCHAR(32) NOT NULL COMMENT ''Retrieval strategy: rag/wiki/disabled'',
  `result_ids` JSON NULL COMMENT ''Result IDs (dataset/chunk/page IDs)'',
  `top_score` DECIMAL(3,2) NULL COMMENT ''Top result score'',
  `injected_tokens` INT NULL COMMENT ''Total tokens injected'',
  `fallback` TINYINT(1) NOT NULL DEFAULT 0 COMMENT ''Fallback triggered: 0=no, 1=yes'',
  `latency_ms` INT NULL COMMENT ''Retrieval latency in milliseconds'',
  `created_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''Created timestamp'',
  PRIMARY KEY (`id`),
  KEY `idx_session_created` (`session_id`, `created_at`),
  KEY `idx_agent_turn` (`agent_id`, `turn_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT=''Knowledge retrieval and injection trace''
', 'SELECT ''Table cb_knowledge_trace already exists'' AS msg');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
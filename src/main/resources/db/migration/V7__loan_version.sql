-- Optimistic locking / insert detection for client-assigned UUIDs (Spring Data JDBC).

ALTER TABLE loans ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

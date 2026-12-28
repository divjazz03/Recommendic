
BEGIN;
ALTER TABLE clinical_orders
    DROP COLUMN createdAt,
    DROP COLUMN updatedAt,
    DROP COLUMN createdBy,
    DROP COLUMN updatedBy;

ALTER TABLE clinical_orders
    ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN created_by TEXT,
    ADD COLUMN updated_by TEXT;
COMMIT ;

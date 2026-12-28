ALTER TABLE clinical_orders
    ADD COLUMN documentation_status TEXT DEFAULT 'DRAFT',
    ADD COLUMN order_id TEXT UNIQUE,
    ADD COLUMN version BIGINT DEFAULT 1;
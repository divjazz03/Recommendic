BEGIN;
ALTER TABLE icd10_codes
    ADD COLUMN search_vector  tsvector GENERATED ALWAYS AS (
        setweight(to_tsvector('english', coalesce(definition, '')), 'A') ||
        setweight(to_tsvector('english', coalesce(domain, '')), 'B') ) STORED;

CREATE INDEX IF NOT EXISTS idx_icd10_codes ON icd10_codes USING gin(search_vector);
CREATE INDEX idx_icd10_codes_trigram ON icd10_codes USING gin(definition gin_trgm_ops);
COMMIT ;

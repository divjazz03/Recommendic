BEGIN;
ALTER TABLE medication_catalogues
    ADD COLUMN search_vector  tsvector GENERATED ALWAYS AS (
        setweight(to_tsvector('english', coalesce(generic_name, '')), 'A') ||
        setweight(to_tsvector('english', coalesce(brand_name, '')), 'B') ) STORED;

CREATE INDEX IF NOT EXISTS idx_medication_catalogues ON medication_catalogues USING gin(search_vector);
COMMIT ;
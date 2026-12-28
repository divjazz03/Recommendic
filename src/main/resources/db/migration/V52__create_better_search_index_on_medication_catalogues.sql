BEGIN;
CREATE INDEX idx_medication_catalogue_trgm ON medication_catalogues USING gin(generic_name gin_trgm_ops);
COMMIT;
ALTER TABLE icd10_codes ADD primary key (sub_code);

ALTER TABLE icd10_codes DROP COLUMN row_id;

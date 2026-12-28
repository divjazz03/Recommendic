BEGIN ;
ALTER TABLE medications
    DROP COLUMN start_date,
    DROP COLUMN end_date;
ALTER TABLE prescriptions
    DROP COLUMN notes;
ALTER TABLE medications
    ADD COLUMN status TEXT NOT NULL DEFAULT 'TO_BE_DISPENSED',
    ADD COLUMN route  TEXT,
    ADD COLUMN pharmacistNotes TEXT,
    ADD COLUMN patientInstructions TEXT,
    ADD COLUMN duration TEXT,
    ADD COLUMN type TEXT;
COMMIT ;
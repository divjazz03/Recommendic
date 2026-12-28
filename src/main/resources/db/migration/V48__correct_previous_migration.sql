BEGIN ;
ALTER TABLE medications
    DROP COLUMN pharmacistNotes,
    DROP COLUMN patientInstructions;
ALTER TABLE medications
    ADD COLUMN pharmacist_notes TEXT,
    ADD COLUMN patient_instructions TEXT;
COMMIT ;
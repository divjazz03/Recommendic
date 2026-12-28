
CREATE TABLE clinical_orders (
    id BIGINT PRIMARY KEY GENERATED ALWAYS AS IDENTITY ,
    orderId TEXT NOT NULL UNIQUE ,
    purpose TEXT NOT NULL ,
    priority TEXT NOT NULL ,
    status TEXT NOT NULL ,
    type TEXT NOT NULL ,
    referral_to TEXT,
    test TEXT,
    imaging TEXT,
    ordered_by TEXT NOT NULL ,
    consultation_id BIGINT REFERENCES consultations(id) NOT NULL ,
    createdBy TEXT ,
    updatedBy TEXT ,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

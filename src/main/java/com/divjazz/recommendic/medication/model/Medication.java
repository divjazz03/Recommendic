package com.divjazz.recommendic.medication.model;

import com.divjazz.recommendic.consultation.model.PatientDiagnosis;
import com.divjazz.recommendic.global.Auditable;
import com.divjazz.recommendic.medication.constants.MedicationStatus;
import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.time.LocalDate;

@Table(name = "medications")
@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Medication extends Auditable {
    @Column(name = "medication_id")
    private final String medicationId = "MDC-" + UlidCreator.getMonotonicUlid();
    @Column(name = "name")
    private String name;
    @Column(name = "dosage")
    private String dosage;
    @Column(name = "frequency")
    private String  frequency;
    @Column(name = "instructions")
    private String instructions;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "prescription_id")
    private Prescription prescription;
    @ManyToOne(optional = false)
    @JoinColumn(name = "diagnosis_id")
    private PatientDiagnosis diagnosis;
    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @Setter
    private MedicationStatus status;
    @Column(name = "route")
    private String route;
    @Column(name = "pharmacist_notes")
    private String pharmacistNotes;
    @Column(name = "patient_instructions")
    private String patientInstructions;
    @Column(name = "duration")
    private String duration;
    @Column(name = "type")
    private String type;
    @Column(name = "catalogue_id")
    private String catalogueId;

}

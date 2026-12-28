package com.divjazz.recommendic.medication.model;

import com.divjazz.recommendic.consultation.model.Consultation;
import com.divjazz.recommendic.consultation.model.PatientDiagnosis;
import com.divjazz.recommendic.global.Auditable;
import com.divjazz.recommendic.medication.constants.PrescriptionStatus;
import com.divjazz.recommendic.user.model.Consultant;
import com.divjazz.recommendic.user.model.Patient;
import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Generated;
import org.hibernate.generator.EventType;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "prescriptions")
public class Prescription extends Auditable {
    @Column(name = "prescriptionId", updatable = false)
    private final String prescriptionId = "PRSC-" + UlidCreator.getMonotonicUlid();
    @OneToMany(mappedBy = "prescription", cascade = CascadeType.PERSIST)
    @Setter
    private Set<Medication> medications;
    @JoinColumn(name = "consultation_id")
    @OneToOne (optional = false)
    private Consultation consultation;
    @Column(name = "self_reported")
    private boolean selfReported;
    @JoinColumn(name = "prescriber")
    @ManyToOne(optional = false)
    private Consultant prescriber;
    @JoinColumn (name = "prescribed_to")
    @ManyToOne (optional = false)
    private Patient prescribedTo;
    @Column (name = "status")
    @Enumerated(EnumType.STRING)
    private PrescriptionStatus status;
    private String diagnosis;


    public void addMedication (Medication medication) {
        if (Objects.nonNull(medications)) {
            medications.add(medication);
        }else{
            medications = new HashSet<>(Set.of(medication));
        }
    }

}

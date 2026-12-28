package com.divjazz.recommendic.medication.repository;

import com.divjazz.recommendic.medication.model.Prescription;
import com.divjazz.recommendic.user.model.Consultant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

    Set<Prescription> findAllByPrescribedTo_UserId(String userId);
    Set<Prescription> findAllByPrescriber_UserId(String prescriberId);
    Optional<Prescription> findPrescriptionByPrescriptionId(String prescriptionId);
    Optional<Prescription> findPrescriptionByConsultation_ConsultationId(String consultationId);
}

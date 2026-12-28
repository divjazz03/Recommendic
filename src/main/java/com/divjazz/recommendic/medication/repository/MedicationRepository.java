package com.divjazz.recommendic.medication.repository;

import com.divjazz.recommendic.medication.model.Medication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {

    Optional<Medication> findByMedicationId(String medicationId);
}

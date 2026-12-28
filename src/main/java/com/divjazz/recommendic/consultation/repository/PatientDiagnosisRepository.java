package com.divjazz.recommendic.consultation.repository;

import com.divjazz.recommendic.consultation.model.PatientDiagnosis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface PatientDiagnosisRepository extends JpaRepository<PatientDiagnosis, Long> {

    Optional<PatientDiagnosis> findByDiagnosisId(String diagnosisId);
    Set<PatientDiagnosis> findByConsultation_ConsultationId(String consultationId);

    Set<PatientDiagnosis> findAllByDiagnosisIdIn(Collection<String> diagnosisIds);
}

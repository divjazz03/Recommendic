package com.divjazz.recommendic.consultation.dto;

import com.divjazz.recommendic.consultation.model.clinicalnote.Diagnosis;

public record PatientDiagnosisDTO(
        String consultationId,
        String diagnosisId,
        String code,
        String codingSystem,
        String name,
        Diagnosis.DiagnosisStatus status,
        Diagnosis.DiagnosisRole type,
        String clinicalNote
) {
}

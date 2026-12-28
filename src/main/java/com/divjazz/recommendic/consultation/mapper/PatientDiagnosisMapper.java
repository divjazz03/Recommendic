package com.divjazz.recommendic.consultation.mapper;

import com.divjazz.recommendic.consultation.dto.PatientDiagnosisDTO;
import com.divjazz.recommendic.consultation.model.PatientDiagnosis;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PatientDiagnosisMapper {
    @Mapping(target = "consultationId", source = "consultation.consultationId")
    PatientDiagnosisDTO toPatientDiagnosisDTO(PatientDiagnosis patientDiagnosis);
}

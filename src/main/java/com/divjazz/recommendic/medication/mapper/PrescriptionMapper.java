package com.divjazz.recommendic.medication.mapper;

import com.divjazz.recommendic.consultation.model.Consultation;
import com.divjazz.recommendic.consultation.model.clinicalnote.Diagnosis;
import com.divjazz.recommendic.medication.dto.MedicationDTO;
import com.divjazz.recommendic.medication.model.Medication;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface PrescriptionMapper {
    @Mapping(target = "id", source = "medicationId")
    @Mapping(target = "diagnosisId", source = "diagnosis.diagnosisId")
    @Mapping(target = "instructions", source = "patientInstructions")
    MedicationDTO toMedicationDTO(Medication medication);
    @Named("primaryDiagnosis")
    default String toPrimaryDiagnosis(Consultation consultation) {
        return consultation.getPrimaryDiagnosis().map(Diagnosis::name).orElse("none");
    }
}

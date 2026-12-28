package com.divjazz.recommendic.medication.mapper;

import com.divjazz.recommendic.medication.controller.payload.PatientPrescriptionResponse;
import com.divjazz.recommendic.medication.model.Prescription;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.WARN)
public interface PatientPrescriptionMapper extends PrescriptionMapper {
    @Mapping(target = "date", source = "createdAt", dateFormat = "yyyy-MM-dd")
    @Mapping(target = "status", source = "status")
    @Mapping(target = "selfReported", source = "selfReported")
    @Mapping(target = "prescribedBy", source = "prescriber.userId")
    @Mapping(target = "id", source = "prescriptionId")
    @Mapping(target = "diagnosis", source = "consultation", qualifiedByName = "primaryDiagnosis")
    @Mapping(target = "medications", source = "medications")
    PatientPrescriptionResponse prescriptionToResponse(Prescription prescription);
}

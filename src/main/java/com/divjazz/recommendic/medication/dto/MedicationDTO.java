package com.divjazz.recommendic.medication.dto;


import com.divjazz.recommendic.medication.constants.MedicationStatus;
import lombok.Builder;

@Builder
public record MedicationDTO (
        String id,
        String prescriptionId,
        String name,
        String dosage,
        String frequency,
        String startDate,
        String endDate,
        String instructions,
        MedicationStatus status,
        String route,
        String pharmacistNotes,
        String duration,
        String type,
        String diagnosisId
) {}

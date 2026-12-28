package com.divjazz.recommendic.medication.controller.payload;

import jakarta.validation.constraints.NotBlank;

public record AddMedicationRequest(
        @NotBlank(message = "medicationId is required") String medicationId,
        @NotBlank(message = "prescriptionId is required")String prescriptionId,
        @NotBlank(message = "type is required")String type,
        @NotBlank(message = "instructions is required")String instructions,
        @NotBlank(message = "duration is required")String duration,
        @NotBlank(message = "dosage is required")String dosage,
        @NotBlank(message = "frequency is required")String frequency,
        @NotBlank(message = "route is required")String route,
        @NotBlank(message = "diagnosisId is required") String diagnosisId,
        String pharmacistNotes
) {
}

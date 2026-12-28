package com.divjazz.recommendic.medication.controller.payload;

import com.divjazz.recommendic.global.validation.annotation.ValidEnum;
import com.divjazz.recommendic.medication.constants.DurationType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedicationRequest(
        @NotBlank(message = "name is required") String name,
        @NotBlank(message = "Dosage is required") String dosage,
        @NotBlank(message = "frequency is required") String medicationFrequency,
        @NotBlank(message = "instructions is required") String instructions,
        @NotBlank(message = "route is required") String route,
        @NotBlank(message = "type is required") String type,
        @NotBlank(message = "diagnosisId is required") String diagnosisId,
        @NotBlank(message = "duration is required") String duration,
        String patientInstructions,
        String pharmacistNotes
) {
}

package com.divjazz.recommendic.medication.controller.payload;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record PrescriptionRequest(
        @NotBlank(message = "consultationId is required") String consultationId,
        @NotBlank(message = "prescribedTo is required") String prescribedTo,
        Set<@Valid MedicationRequest> medications
) {
}

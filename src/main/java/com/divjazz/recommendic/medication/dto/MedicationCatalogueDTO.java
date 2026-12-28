package com.divjazz.recommendic.medication.dto;

public record MedicationCatalogueDTO(
        String medicationId,
        String genericName,
        String brandName,
        String activeIngredient,
        String strength,
        String dosageForm,
        String route,
        String category,
        Boolean requiresPrescription,
        String displayName,
        Boolean isActive
) {
}

package com.divjazz.recommendic.medication.model;

import com.divjazz.recommendic.global.Auditable;
import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;

@Entity
@Table(name = "medication_catalogues")
@RequiredArgsConstructor
@Getter
@Setter
@ToString
public class MedicationCatalogue extends Auditable {
    @Column(name = "medication_id")
    private final String medicationId;
    @Column(name = "generic_name")
    private String genericName;
    @Column(name = "brand_name")
    private String brandName;
    @Column(name = "active_ingredient")
    private String activeIngredient;
    @Column(name = "strength")
    private String strength;
    @Column(name = "dosage_form")
    private String dosageForm;
    @Column(name = "route")
    private String route;
    @Column(name = "therapeutic_class")
    private String category;
    @Column(name = "requires_prescription")
    private Boolean requiresPrescription;
    @Column(name = "display_name")
    private String displayName;
    @Column(name = "is_active")
    private Boolean isActive;

    protected MedicationCatalogue () {
        medicationId = "MED-"+ UlidCreator.getMonotonicUlid().toString();
    }
}

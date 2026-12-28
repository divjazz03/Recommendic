package com.divjazz.recommendic.medication.mapper;

import com.divjazz.recommendic.medication.dto.MedicationCatalogueDTO;
import com.divjazz.recommendic.medication.model.MedicationCatalogue;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface MedicationCatalogueMapper {

    MedicationCatalogueDTO toMedicationCatalogueDTO(MedicationCatalogue medicationCatalogue);
}

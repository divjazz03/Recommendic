package com.divjazz.recommendic.medication.service;

import com.divjazz.recommendic.medication.dto.MedicationCatalogueDTO;
import com.divjazz.recommendic.medication.mapper.MedicationCatalogueMapper;
import com.divjazz.recommendic.medication.repository.MedicationCatalogueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MedicationCatalogueService {


    private final MedicationCatalogueRepository medicalCategoryRepository;
    private final MedicationCatalogueMapper medicationCatalogueMapper;


    public Set<MedicationCatalogueDTO> searchMedicationCatalogues (String searchTerm) {
        var medicalCatalogues = medicalCategoryRepository.findTop10ResultsBySearchTerm(searchTerm);

        return medicalCatalogues.stream().map(medicationCatalogueMapper::toMedicationCatalogueDTO)
                .collect(Collectors.toSet());
    }
}

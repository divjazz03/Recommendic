package com.divjazz.recommendic.medication.controller;

import com.divjazz.recommendic.global.Response;
import com.divjazz.recommendic.medication.dto.MedicationCatalogueDTO;
import com.divjazz.recommendic.medication.service.MedicationCatalogueService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

import static com.divjazz.recommendic.global.RequestUtils.getResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/medication-catalogue")
public class MedicationCatalogueController {

    private final MedicationCatalogueService medicationCatalogueService;

    @GetMapping("/search/{param}")
    public Response<Set<MedicationCatalogueDTO>> searchMedicationCatalogues(@PathVariable String param) {
        var result = medicationCatalogueService.searchMedicationCatalogues(param);

        return getResponse(result, HttpStatus.OK);
    }
}

package com.divjazz.recommendic.consultation.controller;

import com.divjazz.recommendic.consultation.dto.PatientDiagnosisDTO;
import com.divjazz.recommendic.consultation.model.DiagnosisCode;
import com.divjazz.recommendic.consultation.service.PatientDiagnosisService;
import com.divjazz.recommendic.global.Response;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;

import static com.divjazz.recommendic.global.RequestUtils.getResponse;

@RestController
@RequestMapping("/api/v1/diagnoses")
@RequiredArgsConstructor
public class PatientDiagnosisController {


    private final PatientDiagnosisService patientDiagnosisService;
    @GetMapping("/search/{searchTerm}")
    public Response<List<DiagnosisCode>> getDiagnosisCodes(@PathVariable String searchTerm) {
        var result = patientDiagnosisService.searchDDiagnosisCodes(searchTerm);

        return getResponse(result, HttpStatus.OK);
    }

    @GetMapping("/consultation/{consultationId}")
    @PreAuthorize("hasAuthority('ROLE_CONSULTANT')")
    public Response<Set<PatientDiagnosisDTO>> getPatientDiagnoses(@PathVariable String consultationId) {
        var result = patientDiagnosisService.getPatientDiagnosisByConsultationId(consultationId);
        return getResponse(result, HttpStatus.OK);
    }

}

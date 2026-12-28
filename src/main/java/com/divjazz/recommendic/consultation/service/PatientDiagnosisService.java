package com.divjazz.recommendic.consultation.service;

import com.divjazz.recommendic.consultation.dto.PatientDiagnosisDTO;
import com.divjazz.recommendic.consultation.mapper.PatientDiagnosisMapper;
import com.divjazz.recommendic.consultation.model.DiagnosisCode;
import com.divjazz.recommendic.consultation.model.PatientDiagnosis;
import com.divjazz.recommendic.consultation.repository.DiagnosisCodeCatalogueRepository;
import com.divjazz.recommendic.consultation.repository.PatientDiagnosisRepository;
import com.divjazz.recommendic.global.exception.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientDiagnosisService {
    private final PatientDiagnosisRepository patientDiagnosisRepository;
    private final PatientDiagnosisMapper patientDiagnosisMapper;
    private final DiagnosisCodeCatalogueRepository diagnosisCodeCatalogueRepository;

    public PatientDiagnosis getPatientDiagnosisByDiagnosisId(String diagnosisId) {
        return patientDiagnosisRepository.findByDiagnosisId(diagnosisId)
                .orElseThrow(() -> new EntityNotFoundException("Diagnosis not found"));
    }
    @Transactional(readOnly = true)
    public Set<PatientDiagnosisDTO> getPatientDiagnosisByConsultationId(String consultationId) {
        var patientDiagnoses = patientDiagnosisRepository.findByConsultation_ConsultationId(consultationId);
        return patientDiagnoses.stream().map(patientDiagnosisMapper::toPatientDiagnosisDTO).collect(Collectors.toSet());
    }

    public void createNewPatientDiagnoses(Set<PatientDiagnosis> patientDiagnoses) {
        patientDiagnosisRepository.saveAll(patientDiagnoses);
    }

    public List<DiagnosisCode> searchDDiagnosisCodes (String term) {
        return diagnosisCodeCatalogueRepository.searchDiagnosisCodeForICD10(term);
    }

    public Map<String,PatientDiagnosis> getPatientDiagnosisInDiagnosisIdsAsAMap(Set<String> diagnosisIds) {
        Map<String, PatientDiagnosis> diagnosisMap = new HashMap<>();

        Set<PatientDiagnosis> patientDiagnoses = patientDiagnosisRepository.findAllByDiagnosisIdIn(diagnosisIds);
        for(PatientDiagnosis diagnosis : patientDiagnoses) {
           var diagnosisInMap =  diagnosisMap.get(diagnosis.getDiagnosisId());
           if (Objects.isNull(diagnosisInMap)) {
               diagnosisMap.put(diagnosis.getDiagnosisId(), diagnosis);
           }
        }
        return diagnosisMap;
    }

}

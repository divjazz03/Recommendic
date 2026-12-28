package com.divjazz.recommendic.medication.service;

import com.divjazz.recommendic.consultation.model.Consultation;
import com.divjazz.recommendic.consultation.model.PatientDiagnosis;
import com.divjazz.recommendic.consultation.service.ConsultationService;
import com.divjazz.recommendic.consultation.service.PatientDiagnosisService;
import com.divjazz.recommendic.global.exception.AppBadRequestException;
import com.divjazz.recommendic.global.exception.AuthorizationException;
import com.divjazz.recommendic.global.exception.EntityNotFoundException;
import com.divjazz.recommendic.medication.constants.MedicationStatus;
import com.divjazz.recommendic.medication.constants.PrescriptionStatus;
import com.divjazz.recommendic.medication.controller.payload.*;
import com.divjazz.recommendic.medication.dto.MedicationDTO;
import com.divjazz.recommendic.medication.mapper.ConsultantPrescriptionMapper;
import com.divjazz.recommendic.medication.mapper.PatientPrescriptionMapper;
import com.divjazz.recommendic.medication.mapper.PrescriptionMapper;
import com.divjazz.recommendic.medication.model.MedicationCatalogue;
import com.divjazz.recommendic.medication.repository.MedicationCatalogueRepository;
import com.divjazz.recommendic.medication.repository.MedicationRepository;
import com.divjazz.recommendic.user.dto.PatientMedicalData;
import com.divjazz.recommendic.medication.model.Medication;
import com.divjazz.recommendic.medication.model.Prescription;
import com.divjazz.recommendic.medication.repository.PrescriptionRepository;
import com.divjazz.recommendic.security.utils.AuthUtils;
import com.divjazz.recommendic.user.dto.UserDTO;
import com.divjazz.recommendic.user.enums.UserType;
import com.divjazz.recommendic.user.model.Consultant;
import com.divjazz.recommendic.user.model.Patient;
import com.divjazz.recommendic.user.repository.MedicalCategoryRepository;
import com.divjazz.recommendic.user.service.ConsultantService;
import com.divjazz.recommendic.user.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;
    private final MedicationRepository medicationRepository;
    private final AuthUtils authUtils;
    private final PatientService patientService;
    private final ConsultationService consultationService;
    private final PatientPrescriptionMapper patientPrescriptionMapper;
    private final ConsultantPrescriptionMapper consultantPrescriptionMapper;
    private final ConsultantService consultantService;
    private final PatientDiagnosisService patientDiagnosisService;
    private final MedicationCatalogueRepository medicationCatalogueRepository;

    @Transactional
    public PrescriptionResponse createPrescription(PrescriptionRequest request) {
        var currentUser = authUtils.getCurrentUser();
        var isSelfReported = currentUser.userType() == UserType.PATIENT && request.prescribedTo().equals(currentUser.userId());
        Patient patient = isSelfReported
                ? patientService.findPatientByUserId(currentUser.userId())
                : patientService.findPatientByUserId(request.prescribedTo());
        Consultant consultant = consultantService.getReference(currentUser.id());
        Consultation consultation = null;
        if (!isSelfReported) {
            consultation = consultationService.getConsultationById(request.consultationId());
            boolean patientIsPatientOfConsultation =  request.prescribedTo().equals(consultation.getAppointment()
                    .getPatient().getUserId());
            boolean currentUserIsConsultantInConsultation = currentUser.userId().equals(consultation.getAppointment()
                    .getConsultant().getUserId());

            if (!patientIsPatientOfConsultation) {
                throw new AppBadRequestException("The prescribee is not valid for the consultation session");
            }
            if (!currentUserIsConsultantInConsultation) {
                throw new AuthorizationException("You are not authorized to prescribe medication for this consultation session");
            }
        }
        var prescription = Prescription.builder()
                .selfReported(isSelfReported)
                .consultation(consultation)
                .prescribedTo(patient)
                .prescriber(consultant)
                .status(PrescriptionStatus.ACTIVE)
                .diagnosis("")
                .build();
        Set<String> diagnosisIds = request.medications().stream()
                .map(MedicationRequest::diagnosisId)
                .collect(Collectors.toSet());
        var mapOfDiagnosesIdToPatientDiagnoses = patientDiagnosisService
                .getPatientDiagnosisInDiagnosisIdsAsAMap(diagnosisIds);
        Set<Medication> medications = request.medications().stream()
                .map(medicationRequest -> Medication.builder()
                        .name(medicationRequest.name())
                        .dosage(medicationRequest.dosage())
                        .frequency(medicationRequest.medicationFrequency())
                        .prescription(prescription)
                        .instructions(medicationRequest.instructions())
                        .route(medicationRequest.route())
                        .duration(medicationRequest.duration())
                        .type(medicationRequest.type())
                        .pharmacistNotes(medicationRequest.pharmacistNotes())
                        .patientInstructions(medicationRequest.patientInstructions())
                        .status(MedicationStatus.TO_BE_DISPENSED)
                        .diagnosis(mapOfDiagnosesIdToPatientDiagnoses.get(medicationRequest.diagnosisId()))
                        .build()
                )
                .collect(Collectors.toSet());
        prescription.setMedications(medications);

        var savedPrescription = prescriptionRepository.save(prescription);

        return consultantPrescriptionMapper.prescriptionToResponse(savedPrescription);

    }

    @Transactional
    public MedicationDTO discontinueMedication(String medicationId) {
        Medication medication = medicationRepository.findByMedicationId(medicationId)
                .orElseThrow(() -> new EntityNotFoundException("Medication found"));
        medication.setStatus(MedicationStatus.DISCONTINUED);

        return consultantPrescriptionMapper.toMedicationDTO(medication);
    }

    @Transactional
    public MedicationDTO markMedicationAsDispensed(String medicationId) {
        Medication medication = medicationRepository.findByMedicationId(medicationId)
                .orElseThrow(() -> new EntityNotFoundException("Medication not found"));
        medication.setStatus(MedicationStatus.DISPENSED);

        return consultantPrescriptionMapper.toMedicationDTO(medication);
    }

    @Transactional
    public MedicationDTO addMedicationToPrescription(AddMedicationRequest request) {
        UserDTO currentUser = authUtils.getCurrentUser();
        Prescription prescription = prescriptionRepository.findPrescriptionByPrescriptionId(request.prescriptionId())
                .orElseThrow(() -> new EntityNotFoundException("Prescription not found"));
        var prescriber = prescription.getPrescriber();
        if (!currentUser.userId().equals(prescriber.getUserId())) {
            throw new AuthorizationException();
        }
        MedicationCatalogue medicationCatalogue = medicationCatalogueRepository.findByMedicationIdAndIsActiveTrue(request.medicationId())
                .orElseThrow(() -> new EntityNotFoundException("Medication does not exist in catalogue or is not active"));
        PatientDiagnosis patientDiagnosis = patientDiagnosisService.getPatientDiagnosisByDiagnosisId(request.diagnosisId());
        Medication newMedication = Medication.builder()
                .type(request.type())
                .prescription(prescription)
                .name(medicationCatalogue.getGenericName())
                .route(request.route())
                .status(MedicationStatus.TO_BE_DISPENSED)
                .duration(request.duration())
                .dosage(request.dosage())
                .frequency(request.frequency())
                .pharmacistNotes(request.pharmacistNotes())
                .instructions(request.instructions())
                .catalogueId(request.medicationId())
                .diagnosis(patientDiagnosis)
                .build();
        prescription.addMedication(newMedication);
        return patientPrescriptionMapper.toMedicationDTO(newMedication);
    }


    @Transactional(readOnly = true)
    public Set<PrescriptionResponse> getPrescriptions() {
        var currentUser = authUtils.getCurrentUser();

        return switch (currentUser.userType()) {
            case PATIENT -> {
                var prescriptions = prescriptionRepository.findAllByPrescribedTo_UserId(currentUser.userId());
                yield prescriptions.stream()
                        .map(patientPrescriptionMapper::prescriptionToResponse)
                        .collect(Collectors.toSet());
            }
            case CONSULTANT -> {
                var prescriptions = prescriptionRepository.findAllByPrescriber_UserId(currentUser.userId());
                yield prescriptions.stream()
                        .map(consultantPrescriptionMapper::prescriptionToResponse)
                        .collect(Collectors.toSet());
            }
            case ADMIN -> null;
        };

    }

    @Transactional(readOnly = true)
    public PatientPrescriptionResponse getPrescriptionById(String prescriptionId) {
        return prescriptionRepository
                .findPrescriptionByPrescriptionId(prescriptionId)
                .map(patientPrescriptionMapper::prescriptionToResponse)
                .orElseThrow(() -> new EntityNotFoundException("Prescription not found"));

    }
    @Transactional(readOnly = true)
    public PrescriptionResponse getPrescriptionByConsultationId(String consultationId) {
        var currentUser = authUtils.getCurrentUser();
        var prescription = prescriptionRepository.findPrescriptionByConsultation_ConsultationId(consultationId)
                .orElseThrow(() -> new EntityNotFoundException("Prescription does not exist yet for this consultation"));
        return switch (currentUser.userType()) {
            case PATIENT -> patientPrescriptionMapper.prescriptionToResponse(prescription);
            case CONSULTANT -> consultantPrescriptionMapper.prescriptionToResponse(prescription);
            case ADMIN -> null;
        };
    }



    public PatientMedicalData getPatientMedicalData(String patientId) {
        return patientService.getMedicalData(patientId);
    }
    public Set<PatientMedicalData> getPatientMedicalDataFromOngoingConsultations() {
        return consultationService.getMedicalDataFromOngoingConsultations();
    }











}

package com.divjazz.recommendic.medication.controller.payload;

public sealed interface PrescriptionResponse permits PatientPrescriptionResponse, ConsultantPrescriptionResponse {
}

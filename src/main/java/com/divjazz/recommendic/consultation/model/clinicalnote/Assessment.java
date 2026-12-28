package com.divjazz.recommendic.consultation.model.clinicalnote;

import java.util.Set;

public record Assessment(
        String clinicalImpression,
        String primaryDiagnosis,
        Set<String> differentialDiagnoses
) {
}

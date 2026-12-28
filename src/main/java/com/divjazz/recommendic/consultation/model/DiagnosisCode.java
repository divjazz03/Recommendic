package com.divjazz.recommendic.consultation.model;

import lombok.Builder;

@Builder
public record DiagnosisCode(String code, String codingSystem, String domain, String refUrl, String definition) {
}

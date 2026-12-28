package com.divjazz.recommendic.consultation.event;

import java.time.Instant;

public record ConsultationCompletedData(
        String consultationId,
        Instant timeStamp
) implements ConsultationEventData {
    @Override
    public ConsultationEvent getEvent() {
        return ConsultationEvent.CONSULTATION_COMPLETED;
    }
}

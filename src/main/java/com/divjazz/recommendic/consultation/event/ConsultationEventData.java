package com.divjazz.recommendic.consultation.event;


public sealed interface ConsultationEventData permits ConsultationCompletedData, ConsultationEndedWithRescheduleData, ConsultationEndedWithoutFollowUpData, ConsultationStartedData, ConsultationStartedEventData {

    ConsultationEvent getEvent();
}

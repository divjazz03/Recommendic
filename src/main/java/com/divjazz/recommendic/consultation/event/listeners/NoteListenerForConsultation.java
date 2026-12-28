package com.divjazz.recommendic.consultation.event.listeners;

import com.divjazz.recommendic.consultation.event.ConsultationCompletedData;
import com.divjazz.recommendic.consultation.event.ConsultationEndedWithoutFollowUpData;
import com.divjazz.recommendic.consultation.event.ConsultationEvent;
import com.divjazz.recommendic.consultation.event.ConsultationEventData;
import com.divjazz.recommendic.consultation.service.ClinicalNoteService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class NoteListenerForConsultation {
    private final ClinicalNoteService clinicalNoteService;
    @EventListener
    @Transactional
    void onConsultationEvent (ConsultationEventData eventData) {
        if (eventData.getEvent() == ConsultationEvent.CONSULTATION_COMPLETED) {
            var data = (ConsultationCompletedData) eventData;
            handleNoteFinalization(data.consultationId());
        }
    }

    private void handleNoteFinalization (String consultationId) {
        var clinicalNote = clinicalNoteService.getNoteByConsultationId(consultationId);
        clinicalNoteService.finalizeNote(clinicalNote);
    }
}

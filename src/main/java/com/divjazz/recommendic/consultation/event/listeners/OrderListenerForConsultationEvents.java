package com.divjazz.recommendic.consultation.event.listeners;

import com.divjazz.recommendic.consultation.event.ConsultationCompletedData;
import com.divjazz.recommendic.consultation.event.ConsultationEvent;
import com.divjazz.recommendic.consultation.event.ConsultationEventData;
import com.divjazz.recommendic.consultation.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Component
public class OrderListenerForConsultationEvents {

    private final OrderService orderService;
    @EventListener
    @Transactional
    void onConsultationEvent (ConsultationEventData eventData) {
        if (eventData.getEvent() == ConsultationEvent.CONSULTATION_COMPLETED) {
            var data = (ConsultationCompletedData) eventData;
            handleOrderFinalization(data.consultationId());
        }
    }

    private void handleOrderFinalization(String consultationId) {
        var clinicalOrders = orderService.getOrderByConsultationId(consultationId);
        orderService.finalizeOrders(clinicalOrders);
    }
}

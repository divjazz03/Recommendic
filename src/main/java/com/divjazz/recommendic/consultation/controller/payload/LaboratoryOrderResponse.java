package com.divjazz.recommendic.consultation.controller.payload;

import com.divjazz.recommendic.consultation.enums.DocumentationStatus;
import com.divjazz.recommendic.consultation.model.order.OrderPriority;
import com.divjazz.recommendic.consultation.model.order.OrderStatus;
import com.divjazz.recommendic.consultation.model.order.OrderType;
import lombok.Getter;

@Getter
public final class LaboratoryOrderResponse extends OrderResponse {
    private final String test;

    public LaboratoryOrderResponse(String purpose,
                                   OrderPriority priority,
                                   String orderId,
                                   OrderStatus status,
                                   String orderedBy,
                                   OrderType type,
                                   DocumentationStatus documentationStatus,
                                   String test) {
        super(purpose, priority, orderId, status, orderedBy, type, documentationStatus);
        this.test = test;
    }
}

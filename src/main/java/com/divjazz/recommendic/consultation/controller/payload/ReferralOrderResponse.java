package com.divjazz.recommendic.consultation.controller.payload;


import com.divjazz.recommendic.consultation.enums.DocumentationStatus;
import com.divjazz.recommendic.consultation.model.order.OrderPriority;
import com.divjazz.recommendic.consultation.model.order.OrderStatus;
import com.divjazz.recommendic.consultation.model.order.OrderType;
import lombok.Getter;

@Getter
public final class ReferralOrderResponse extends OrderResponse{
    private final String referredTo;

    public ReferralOrderResponse(String purpose,
                                 OrderPriority priority,
                                 String orderId,
                                 OrderStatus status,
                                 String orderedBy,
                                 OrderType type,
                                 DocumentationStatus documentationStatus,
                                 String referredTo) {
        super(purpose, priority, orderId, status, orderedBy, type, documentationStatus);
        this.referredTo = referredTo;
    }
}

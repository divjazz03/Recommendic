package com.divjazz.recommendic.consultation.controller.payload;

import com.divjazz.recommendic.consultation.enums.DocumentationStatus;
import com.divjazz.recommendic.consultation.model.order.OrderPriority;
import com.divjazz.recommendic.consultation.model.order.OrderStatus;
import com.divjazz.recommendic.consultation.model.order.OrderType;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = LaboratoryOrderResponse.class, name = "LABORATORY"),
        @JsonSubTypes.Type(value = ReferralOrderResponse.class, name = "REFERRAL"),
        @JsonSubTypes.Type(value = ImagingOrderResponse.class, name = "IMAGING")
})
public sealed abstract class OrderResponse permits LaboratoryOrderResponse, ReferralOrderResponse, ImagingOrderResponse  {
    private String purpose;
    private OrderPriority priority;
    private String orderId;
    private OrderStatus status;
    private String orderedBy;
    private OrderType type;
    private DocumentationStatus documentationStatus;
}

package com.divjazz.recommendic.consultation.controller.payload;

import com.divjazz.recommendic.consultation.model.order.OrderPriority;
import com.divjazz.recommendic.consultation.model.order.OrderStatus;
import com.divjazz.recommendic.global.validation.annotation.ValidEnum;
import jakarta.validation.constraints.NotBlank;

public record OrderUpdateRequest(
        @NotBlank String orderId,
        String name,
        String purpose,
        @ValidEnum(enumClass = OrderPriority.class) String priority
) {
}

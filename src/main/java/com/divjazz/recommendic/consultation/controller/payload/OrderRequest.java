package com.divjazz.recommendic.consultation.controller.payload;

import com.divjazz.recommendic.consultation.model.order.OrderPriority;
import com.divjazz.recommendic.consultation.model.order.OrderType;
import com.divjazz.recommendic.global.validation.annotation.ValidEnum;
import jakarta.validation.constraints.NotBlank;

public record OrderRequest (
        @ValidEnum(enumClass = OrderPriority.class) String priority,
        @NotBlank String purpose,
        @ValidEnum(enumClass = OrderType.class) String type,
        @NotBlank String name,
        @NotBlank String consultationId
) {
}

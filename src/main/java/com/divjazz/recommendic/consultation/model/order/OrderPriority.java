package com.divjazz.recommendic.consultation.model.order;

import java.util.Objects;

public enum OrderPriority {
    CRITICAL, HIGH, ROUTINE, LOW;

    public static OrderPriority fromValue (String value) {
        if (Objects.isNull(value)) {
            throw new IllegalArgumentException("Value of Order priority should not be null");
        }

        for (OrderPriority orderPriority : OrderPriority.values()) {
            if (orderPriority.toString().equalsIgnoreCase(value)) {
                return orderPriority;
            }
        }
        throw new IllegalArgumentException("order priority %s is invalid".formatted(value));
    }
}

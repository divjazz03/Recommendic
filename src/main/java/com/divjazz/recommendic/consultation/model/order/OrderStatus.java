package com.divjazz.recommendic.consultation.model.order;

import java.util.Objects;

public enum OrderStatus {
    PENDING, NOT_ORDERED, COMPLETED;

    public static OrderStatus fromValue (String value) {
        if (Objects.isNull(value)) {
            throw new IllegalArgumentException("Value of Order status should not be null");
        }

        for (OrderStatus orderStatus: OrderStatus.values()) {
            if (orderStatus.toString().equalsIgnoreCase(value)) {
                return orderStatus;
            }
        }
        throw new IllegalArgumentException("order status %s is invalid".formatted(value));
    }
}

package com.divjazz.recommendic.consultation.model.order;


import java.util.Objects;

public enum OrderType {
    LABORATORY, IMAGING, REFERRAL;

    public static OrderType fromValue (String value) {
        if (Objects.isNull(value)) {
            throw new IllegalArgumentException("Value of Order type should not be null");
        }

        for (OrderType orderType : OrderType.values()) {
            if (orderType.toString().equalsIgnoreCase(value)) {
                return orderType;
            }
        }
        throw new IllegalArgumentException("order type %s is invalid".formatted(value));
    }
}

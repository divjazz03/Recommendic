package com.divjazz.recommendic.consultation.transformer;

import com.divjazz.recommendic.consultation.model.order.OrderType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class OrderTypeConverter implements AttributeConverter<OrderType, String> {

    @Override
    public String convertToDatabaseColumn(OrderType attribute) {
        return switch (attribute) {
            case LABORATORY -> "LaboratoryOrder";
            case IMAGING -> "ImagingOrder";
            case REFERRAL -> "ReferralOrder";
        };
    }

    @Override
    public OrderType convertToEntityAttribute(String dbData) {
        return switch (dbData) {
            case "ImagingOrder" -> OrderType.IMAGING;
            case "ReferralOrder" -> OrderType.REFERRAL;
            case null, default -> OrderType.LABORATORY;
        };
    }
}

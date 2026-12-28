package com.divjazz.recommendic.consultation.model.order;

import com.divjazz.recommendic.consultation.model.Consultation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Entity
@NoArgsConstructor
public class LaboratoryOrder extends Order {
    @Column(name = "test", nullable = false)
    private String test;
    public LaboratoryOrder (String test,
                     String orderedBy,
                     String purposeOrNote,
                     OrderPriority priority,
                     Consultation consultation) {
        super(purposeOrNote, priority, OrderStatus.PENDING,orderedBy, OrderType.LABORATORY,consultation);
        this.test = test;
    }

    @Override
    public String toString() {
        return "LaboratoryOrder{" +
                "test='" + test + '\'' +
                '}';
    }
}

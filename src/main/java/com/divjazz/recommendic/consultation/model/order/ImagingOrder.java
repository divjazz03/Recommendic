package com.divjazz.recommendic.consultation.model.order;

import com.divjazz.recommendic.consultation.model.Consultation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@Entity
@Getter
@Setter
public class ImagingOrder extends Order {
    @Column(name = "imaging", nullable = false)
    private String imaging;
    public ImagingOrder (String imaging,
                  String orderedBy,
                  String purposeOrNote,
                  OrderPriority priority,
                  Consultation consultation) {
        super(purposeOrNote, priority, OrderStatus.PENDING,orderedBy, OrderType.IMAGING, consultation);
        this.imaging = imaging;
    }
}

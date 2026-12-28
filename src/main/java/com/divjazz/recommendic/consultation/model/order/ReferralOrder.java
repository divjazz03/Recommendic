package com.divjazz.recommendic.consultation.model.order;

import com.divjazz.recommendic.consultation.model.Consultation;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class ReferralOrder extends Order{
    @Column(name = "referral_to", nullable = false)
    private String referralTo;
    public ReferralOrder (String referralTo,
                   String orderedBy,
                   String purposeOrNote,
                   OrderPriority priority,
                   Consultation consultation) {
        super(purposeOrNote, priority, OrderStatus.PENDING,orderedBy, OrderType.REFERRAL, consultation);
        this.referralTo = referralTo;
    }
}

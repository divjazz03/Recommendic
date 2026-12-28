package com.divjazz.recommendic.consultation.model.order;

import com.divjazz.recommendic.consultation.enums.DocumentationStatus;
import com.divjazz.recommendic.consultation.model.Consultation;
import com.divjazz.recommendic.consultation.transformer.OrderTypeConverter;
import com.divjazz.recommendic.global.Auditable;
import com.divjazz.recommendic.user.transformer.BloodTypeConverter;
import com.github.f4b6a3.ulid.UlidCreator;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type")
@Entity
@Table(name = "clinical_orders")
public class Order extends Auditable {
    @Column (name = "order_id")
    private final String orderId = "ORD-" + UlidCreator.getMonotonicUlid();
    @Column(name = "purpose")
    private String purposeOrNote;
    @Column(name = "priority")
    @Enumerated(EnumType.STRING)
    private OrderPriority priority;
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @Column(name = "documentation_status")
    @Enumerated(EnumType.STRING)
    private DocumentationStatus documentationStatus;
    @Column(name = "version")
    private Integer version;
    @Column(name = "ordered_by")
    private String orderedBy;
    @Column(name = "type", insertable = false, updatable = false)
    @Convert(converter = OrderTypeConverter.class)
    private OrderType type;
    @JoinColumn(name = "consultation_id")
    @ManyToOne(fetch = FetchType.LAZY)
    private Consultation consultation;

    public Order(String purposeOrNote, OrderPriority priority, OrderStatus status, String orderedBy, OrderType type, Consultation consultation) {
        this.purposeOrNote = purposeOrNote;
        this.priority = priority;
        this.status = status;
        this.orderedBy = orderedBy;
        this.type = type;
        this.consultation = consultation;
        this.version = 1;
        this.documentationStatus = DocumentationStatus.DRAFT;
    }

    @Override
    public String toString() {
        return "Order{" +
                "orderId='" + orderId + '\'' +
                ", purposeOrNote='" + purposeOrNote + '\'' +
                ", priority=" + priority +
                ", status=" + status +
                ", documentationStatus=" + documentationStatus +
                ", version=" + version +
                ", orderedBy='" + orderedBy + '\'' +
                ", type=" + type +
                '}';
    }
}

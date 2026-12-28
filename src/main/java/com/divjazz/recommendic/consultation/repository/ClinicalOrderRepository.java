package com.divjazz.recommendic.consultation.repository;

import com.divjazz.recommendic.consultation.model.order.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface ClinicalOrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderId(String orderId);
    Optional<Order> findTop1ByConsultation_ConsultationIdOrderByVersionDesc(String consultationId);

    Set<Order> findAllByConsultation_ConsultationId(String consultationConsultationId);
}

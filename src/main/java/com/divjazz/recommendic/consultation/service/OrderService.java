package com.divjazz.recommendic.consultation.service;

import com.divjazz.recommendic.consultation.controller.payload.*;
import com.divjazz.recommendic.consultation.enums.DocumentationStatus;
import com.divjazz.recommendic.consultation.model.Consultation;
import com.divjazz.recommendic.consultation.model.order.*;
import com.divjazz.recommendic.consultation.repository.ClinicalOrderRepository;
import com.divjazz.recommendic.global.exception.EntityNotFoundException;
import com.divjazz.recommendic.security.utils.AuthUtils;
import com.divjazz.recommendic.user.dto.UserDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final AuthUtils authUtils;
    private final ConsultationService consultationService;
    private final ClinicalOrderRepository clinicalOrderRepository;

    public OrderResponse createNewOrder(OrderRequest request) {
        var currentUser = authUtils.getCurrentUser();
        Consultation consultation = consultationService.getConsultationById(request.consultationId());
        Order order = getOrder(request, currentUser, consultation);

        order = clinicalOrderRepository.save(order);

        return getOrderResponse(order, null);
    }
    @Transactional
    public OrderResponse updateOrder(OrderUpdateRequest request) {
        Order order = clinicalOrderRepository.findByOrderId(request.orderId())
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        switch (order.getType()) {
            case IMAGING -> ((ImagingOrder) order).setImaging(request.name());
            case LABORATORY -> ((LaboratoryOrder) order).setTest(request.name());
            case REFERRAL -> ((ReferralOrder) order).setReferralTo(request.name());
        }
        updateGeneralOrder(request, order);

        return getOrderResponse(order, null);
    }
    @Transactional(readOnly = true)
    public OrderResponse getOrderByOrderId (String orderId) {
        Order order = clinicalOrderRepository.findByOrderId(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order not found"));

        return getOrderResponse(
                order,
                order.getConsultation()
                        .getAppointment()
                        .getConsultant()
                        .getProfile()
                        .getUserName()
                        .getFullName());
    }

    @Transactional(readOnly = true)
    public Set<OrderResponse> getAllOrdersForConsultation (String consultationId) {
        Consultation consultation = consultationService.getConsultationById(consultationId);
        String consultantName = consultation
                .getAppointment()
                .getConsultant()
                .getProfile()
                .getUserName()
                .getFullName();
        Set<Order> orders = clinicalOrderRepository.findAllByConsultation_ConsultationId(consultationId);
        return orders.stream()
                .map(order -> getOrderResponse(order,consultantName))
                .collect(Collectors.toSet());
    }


    private void updateGeneralOrder(OrderUpdateRequest orderUpdateRequest, Order order) {
        if (Objects.nonNull(orderUpdateRequest.priority())) {
            order.setPriority(OrderPriority.fromValue(orderUpdateRequest.priority()));
        }
        if (Objects.nonNull(orderUpdateRequest.purpose())) {
            order.setPurposeOrNote(orderUpdateRequest.purpose());
        }
    }

    public Set<Order> getOrderByConsultationId (String consultationId) {
        return clinicalOrderRepository.findAllByConsultation_ConsultationId(consultationId);
    }

    public void finalizeOrders (Set<Order> order) {
        order.forEach(order1 -> order1.setDocumentationStatus(DocumentationStatus.SIGNED));
        clinicalOrderRepository.saveAll(order);
    }

    private static @NonNull OrderResponse getOrderResponse(Order order, String orderedBy) {
        return switch (order.getType()) {
            case LABORATORY -> {
                LaboratoryOrder laboratoryOrder = (LaboratoryOrder) order;
                yield new LaboratoryOrderResponse(order.getPurposeOrNote(),
                        order.getPriority(),
                        order.getOrderId(),
                        order.getStatus(),
                        Optional.ofNullable(orderedBy).orElse(order.getOrderedBy()),
                        order.getType(),
                        order.getDocumentationStatus(),
                        laboratoryOrder.getTest());
            }
            case IMAGING -> {
                ImagingOrder imagingOrder = (ImagingOrder) order;
                yield new ImagingOrderResponse(order.getPurposeOrNote(),
                        order.getPriority(),
                        order.getOrderId(),
                        order.getStatus(),
                        Optional.ofNullable(orderedBy).orElse(order.getOrderedBy()),
                        order.getType(),
                        order.getDocumentationStatus(),
                        imagingOrder.getImaging());
            }
            case REFERRAL -> {
                ReferralOrder referralOrder = (ReferralOrder) order;
                yield new ReferralOrderResponse(order.getPurposeOrNote(),
                        order.getPriority(),
                        order.getOrderId(),
                        order.getStatus(),
                        Optional.ofNullable(orderedBy).orElse(order.getOrderedBy()),
                        order.getType(),
                        order.getDocumentationStatus(),
                        referralOrder.getReferralTo());
            }
        };
    }

    private static @NonNull Order getOrder(OrderRequest request, UserDTO currentUser, Consultation consultation) {
        return switch (OrderType.fromValue(request.type())) {
            case LABORATORY -> new LaboratoryOrder(
                    request.name(),
                    currentUser.userId(),
                    request.purpose(),
                    OrderPriority.fromValue(request.priority()), consultation
            );
            case IMAGING -> new ImagingOrder(
                    request.name(),
                    currentUser.userId(),
                    request.purpose(),
                    OrderPriority.fromValue(request.priority()), consultation
            );
            case REFERRAL -> new ReferralOrder(
                    request.name(),
                    currentUser.userId(),
                    request.purpose(),
                    OrderPriority.fromValue(request.priority()), consultation
            );
        };
    }
}

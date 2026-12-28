package com.divjazz.recommendic.consultation.controller;

import com.divjazz.recommendic.consultation.controller.payload.OrderRequest;
import com.divjazz.recommendic.consultation.controller.payload.OrderResponse;
import com.divjazz.recommendic.consultation.controller.payload.OrderUpdateRequest;
import com.divjazz.recommendic.consultation.service.OrderService;
import com.divjazz.recommendic.global.Response;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

import static com.divjazz.recommendic.global.RequestUtils.getResponse;

@RestController
@RequestMapping("/api/v1/clinical-orders")
@RequiredArgsConstructor
public class ClinicalOrderController {

    private final OrderService orderService;

    @GetMapping("/{id}")
    public Response<OrderResponse> getOrderById (@PathVariable String id) {
        var result = orderService.getOrderByOrderId(id);
        return getResponse(result, HttpStatus.OK);
    }
    @GetMapping("/consultations/{id}")
    public Response<Set<OrderResponse>> getOrdersForConsultation(@PathVariable String id) {
        var result = orderService.getAllOrdersForConsultation(id);
        return getResponse(result, HttpStatus.OK);
    }

    @PostMapping
    public Response<OrderResponse> createNewOrder (@RequestBody @Valid OrderRequest request) {
        var result = orderService.createNewOrder(request);
        return getResponse(result, HttpStatus.CREATED);
    }

    @PatchMapping
    public Response<OrderResponse> updateOrder (@RequestBody @Valid OrderUpdateRequest updateRequest) {
        var result = orderService.updateOrder(updateRequest);
        return getResponse(result, HttpStatus.OK);
    }
}

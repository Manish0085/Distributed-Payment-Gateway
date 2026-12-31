package com.razorpay.payment_service.service.impl;

import com.razorpay.common_lib.enums.EventAggregateType;
import com.razorpay.common_lib.enums.OrderStatus;
import com.razorpay.payment_service.dto.request.CreateOrderRequest;
import com.razorpay.payment_service.dto.response.OrderResponse;
import com.razorpay.payment_service.entity.OrderRecord;
import com.razorpay.payment_service.outbox.OutboxEventPublisher;
import com.razorpay.payment_service.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderPersistenceService
{

    private final OrderRepository orderRepository;
    private final OutboxEventPublisher eventPublisher;


    @Transactional
    public OrderResponse persist(UUID merchantId, CreateOrderRequest request, UUID customerId,
                                 int defaultOrderExpiryMinutes) {

        OrderRecord order = OrderRecord.builder()
                .receipt(request.receipt())
                .amount(request.money())
                .notes(request.notes())
                .merchantId(merchantId)
                .customerId(customerId)
                .orderStatus(OrderStatus.CREATED)
                .expiresAt(request.expiresAt() != null? request.expiresAt(): Instant.now().plusSeconds(defaultOrderExpiryMinutes))
                .build();

        order = orderRepository.save(order);

        eventPublisher.publish(EventAggregateType.ORDER, order.getId(),"ORDER_CREATED",
                Map.of("orderId", order.getId(),
                        "merchantId", order.getMerchantId(),
                        "orderStatus", order.getOrderStatus().name(),
                        "amountUnits", order.getAmount(),
                        "amountCurrency", order.getAmount().getCurrency())
        );

        return new OrderResponse(order.getId(), order.getMerchantId(), order.getCustomerId(),
                order.getReceipt(), order.getAmount(),
                order.getOrderStatus(), order.getAttempts(), order.getNotes(),
                order.getExpiresAt(), null);
    }
}

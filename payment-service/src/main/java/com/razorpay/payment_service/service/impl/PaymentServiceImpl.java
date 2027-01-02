package com.razorpay.payment_service.service.impl;
import com.razorpay.common_lib.enums.EventAggregateType;
import com.razorpay.common_lib.enums.OrderStatus;
import com.razorpay.common_lib.enums.PaymentEvent;
import com.razorpay.common_lib.enums.PaymentStatus;
import com.razorpay.common_lib.exception.BusinessRuleViolationException;
import com.razorpay.common_lib.exception.ResourceNotFoundException;
import com.razorpay.payment_service.dto.request.PaymentInitRequest;
import com.razorpay.payment_service.dto.response.PaymentResponse;
import com.razorpay.payment_service.entity.OrderRecord;
import com.razorpay.payment_service.entity.Payment;
import com.razorpay.payment_service.gateway.PaymentGatewayRouter;
import com.razorpay.payment_service.gateway.dto.PaymentRequest;
import com.razorpay.payment_service.gateway.dto.PaymentResult;
import com.razorpay.payment_service.mapper.PaymentMapper;
import com.razorpay.payment_service.outbox.OutboxEventPublisher;
import com.razorpay.payment_service.repository.OrderRepository;
import com.razorpay.payment_service.repository.PaymentRepository;
import com.razorpay.payment_service.saga.PaymentAuthorizationRecorder;
import com.razorpay.payment_service.service.PaymentService;
import com.razorpay.payment_service.statemachine.PaymentTransitionService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;


@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class PaymentServiceImpl implements PaymentService {

    OrderRepository orderRepository;
    PaymentRepository paymentRepository;

    PaymentGatewayRouter gatewayRouter;

    PaymentMapper paymentMapper;

    PaymentTransitionService paymentTransitionService;

    PaymentGatewayRouter paymentGatewayRouter;

    OutboxEventPublisher eventPublisher;
    PaymentAuthorizationRecorder paymentAuthorizationRecorder;


    @Override
    public PaymentResponse initiate(UUID merchantId, PaymentInitRequest request, String idempotencyKey){
//        OrderRecord order = orderRepository.findByIdAndMerchantId(request.orderId(), merchantId)
//                .orElseThrow(() -> new ResourceNotFoundException("ORDER_NOT_FOUND", "Order with id " + request.orderId() + " not found"));

        if (idempotencyKey != null) {
            var existing = paymentAuthorizationRecorder.findExistingAttempt(merchantId, idempotencyKey);
            if (existing.isPresent()) {
                log.info("Idempotency replay for paymentId: {}", existing.get().id());
                return existing.get();
            }
        }

        Payment payment = paymentAuthorizationRecorder.recordPayment(merchantId, request, idempotencyKey);


        PaymentRequest paymentRequest = new PaymentRequest(
                payment.getId(),
                request.orderId(),
                merchantId,
                payment.getAmount(),
                request.method(),
                request.methodDetails()
        );

        PaymentResult result = null;
        try {
            result = paymentGatewayRouter.initiate(paymentRequest);
        } catch (Exception e) {
            paymentAuthorizationRecorder.compensateAuthorizationFailure(payment.getId(),
                    "PAYMENT_GATEWAY_ROUTER_UNREACHABLE", e.getMessage());
        }

        return paymentAuthorizationRecorder.applyGatewayResult(payment.getId(), result);

    }

    @Override
    @Transactional
    public PaymentResponse capture(UUID merchantId, UUID paymentId) {

//        Payment payment  = paymentRepository.findByIdAndMerchantId(paymentId, merchantId)
//                .orElseThrow(()-> new ResourceNotFoundException("PAYMENT_NOT_FOUND", "Payment not found with id: " + paymentId));
        Payment payment  = paymentRepository.findByIdAndMerchantIdForUpdate(paymentId, merchantId)
                        .orElseThrow(()-> new ResourceNotFoundException("PAYMENT_NOT_FOUND", "Payment not found with id: " + paymentId));

        paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
        PaymentResult result = gatewayRouter.capture(payment.getMethod(), paymentId);

        if (result instanceof PaymentResult.Success success) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
            payment.setCapturedAt(Instant.now());
            log.info("Payment captured, paymentId: {}", paymentId);

        } else if (result instanceof PaymentResult.Failure failure) {
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
            payment.setErrorCode(failure.errorCode());
            payment.setErrorDescription(failure.description());
            log.warn("Payment capture Failed, paymentId: {}", paymentId);
        }

        payment = paymentRepository.save(payment);
        // TODO: send an outbox (kafka event)

        eventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(),"PAYMENT_STATUS_CHANGED",
                Map.of("orderId", payment.getOrder().getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", merchantId.toString(),
                        "paymentStatus", payment.getPaymentStatus().name(),
                        "amountUnits", payment.getAmount(),
                        "amountCurrency", payment.getAmount().getCurrency(),
                        "paymentMethod", payment.getMethod())
        );

        return paymentMapper.toResponse(payment);
    }

    @Override
    @Transactional
    public void resolveAuthorization(UUID paymentId, boolean approve, String bankRef, String errorCode, String errorDescription) {
//        Payment payment = paymentRepository.findById(paymentId)
//                .orElseThrow(() -> new ResourceNotFoundException("PAYMENT_NOT_FOUND", "Payment with Id " + paymentId + " not found"));

        Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("PAYMENT_NOT_FOUND", "Payment with Id " + paymentId + " not found"));

        if (payment.getPaymentStatus() != PaymentStatus.AUTHORIZING) {
            log.warn("Payment is not in the Authorizing state, paymentId {}, status {}", paymentId, payment.getPaymentStatus());
            return;
        }

        OrderRecord orderRecord = payment.getOrder();
        if (approve) {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_SUCCESS);
            payment.setBankReference(bankRef);
            payment.setAuthorizedAt(Instant.now());

            // Auto Capture
            paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_REQUEST);
            PaymentResult captureResult = paymentGatewayRouter.capture(payment.getMethod(), paymentId);

            if (captureResult instanceof PaymentResult.Success success) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_SUCCESS);
                payment.setCapturedAt(Instant.now());
                orderRecord.setOrderStatus(OrderStatus.PAID);
            } else if (captureResult instanceof PaymentResult.Failure failure) {
                paymentTransitionService.apply(payment, PaymentEvent.CAPTURE_FAIL);
                payment.setErrorCode(failure.errorCode());
                payment.setErrorDescription(failure.description());
            }

        } else {
            paymentTransitionService.apply(payment, PaymentEvent.AUTHORIZE_FAIL);
            payment.setErrorCode(errorCode);
            payment.setErrorDescription(errorDescription);
        }
        paymentRepository.save(payment);
        orderRepository.save(orderRecord);

        // TODO: send an outbox (kafka event)
        eventPublisher.publish(EventAggregateType.PAYMENT, payment.getId(),"PAYMENT_STATUS_CHANGED",
                Map.of("orderId", payment.getOrder().getId().toString(),
                        "paymentId", payment.getId().toString(),
                        "merchantId", payment.getMerchantId().toString(),
                        "paymentStatus", payment.getPaymentStatus().name(),
                        "amountUnits", payment.getAmount(),
                        "amountCurrency", payment.getAmount().getCurrency(),
                        "paymentMethod", payment.getMethod())
        );


    }
}

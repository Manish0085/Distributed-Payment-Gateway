package com.razorpay.payment_service.statemachine;

import com.razorpay.common_lib.context.MerchantContext;
import com.razorpay.common_lib.enums.PaymentActor;
import com.razorpay.common_lib.enums.PaymentEvent;
import com.razorpay.common_lib.enums.PaymentStatus;
import com.razorpay.common_lib.exception.InvalidStateTransitionException;
import com.razorpay.payment_service.entity.Payment;
import com.razorpay.payment_service.entity.PaymentTransitionLog;
import com.razorpay.payment_service.repository.PaymentTransitionLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {

    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;
    private final MerchantContext merchantContext;

    public PaymentStatus apply(Payment payment, PaymentEvent event) {
        PaymentStatus next = paymentStateMachine.transition(payment.getPaymentStatus(), event);


        if (next == null) {
            throw new InvalidStateTransitionException(payment.getPaymentStatus().name(), event.name());
        }

        PaymentTransitionLog log = PaymentTransitionLog.builder()
                .payment(payment)
                .fromStatus(payment.getPaymentStatus())
                .event(event)
                .toStatus(next)
                .actor(getPaymentActor())
                .occurredAt(Instant.now())
                .build();

        payment.setPaymentStatus(next);

        paymentTransitionLogRepository.save(log);
        return next;
    }

    private PaymentActor getPaymentActor() {
        try {
            String keyId = merchantContext.getKeyId();
            UUID merchantId = merchantContext.getMerchantId();

            if (keyId != null && !keyId.isBlank()) {
                return PaymentActor.CUSTOMER;
            } else if(merchantId != null) {
                return PaymentActor.MERCHANT;
            }
        }catch (Exception ignored) {

        }
        return PaymentActor.SYSTEM;
    }
}

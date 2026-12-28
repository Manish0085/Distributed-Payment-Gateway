package com.razorpay.payment_service.statemachine;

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

@Service
@RequiredArgsConstructor
public class PaymentTransitionService {

    private final PaymentTransitionLogRepository paymentTransitionLogRepository;
    private final PaymentStateMachine paymentStateMachine;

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
                .actor(PaymentActor.SYSTEM) // TODO: fetch Merchant context to identify actor
                .occurredAt(Instant.now())
                .build();

        payment.setPaymentStatus(next);

        paymentTransitionLogRepository.save(log);
        return next;
    }
}

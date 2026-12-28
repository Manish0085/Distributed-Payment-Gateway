package com.razorpay.payment_service.service.impl;


import com.razorpay.common_lib.dto.PaymentSettlementView;
import com.razorpay.common_lib.enums.PaymentStatus;
import com.razorpay.payment_service.api.PaymentLookupService;
import com.razorpay.payment_service.entity.Payment;
import com.razorpay.payment_service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentLookupServiceImpl implements PaymentLookupService {

    private final PaymentRepository paymentRepository;
    @Override
    @Transactional
    public List<PaymentSettlementView> findUnsettledCapturedPayments(UUID merchantId) {
        List<Payment> payments = paymentRepository.findByMerchantIdAndPaymentStatusForUpdate(merchantId, PaymentStatus.CAPTURED);

        return payments.stream()
                .map(payment -> new PaymentSettlementView(
                        payment.getId(),
//                        payment.getAmount().getAmountUnits(),
                        0, 0, // TODO: replace with actual refund values from RefundRepository
                        payment.getAmount().getCurrency()
                )).toList();
    }

    @Override
    @Transactional
    public void markSettled(List<UUID> paymentList) {
        Instant now = Instant.now();
        List<Payment> payments = paymentRepository.findAllById(paymentList);
        for (Payment payment: payments) {
            payment.setPaymentStatus(PaymentStatus.SETTLED);
            payment.setSettledAt(now);

        }

        paymentRepository.saveAll(payments);
    }
}

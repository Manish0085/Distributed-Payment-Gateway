package com.razorpay.operations_service.settlement;


import com.razorpay.common_lib.dto.PaymentSettlementView;
import com.razorpay.common_lib.dto.SettlementBankDetails;
import com.razorpay.common_lib.entity.Money;
import com.razorpay.common_lib.enums.EventAggregateType;
import com.razorpay.common_lib.enums.SettlementStatus;
import com.razorpay.common_lib.exception.ResourceNotFoundException;
import com.razorpay.operations_service.client.MerchantServiceClient;
import com.razorpay.operations_service.client.PaymentServiceClient;
import com.razorpay.operations_service.entity.Settlement;
import com.razorpay.operations_service.entity.SettlementPayment;
import com.razorpay.operations_service.entity.SettlementPaymentId;
import com.razorpay.operations_service.outbox.OutboxEventPublisher;
import com.razorpay.operations_service.repository.SettlementPaymentRepository;
import com.razorpay.operations_service.repository.SettlementRepository;
import com.razorpay.operations_service.settlement.dto.BankTransferResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Component
@Slf4j
@RequiredArgsConstructor
public class SettlementTransactionExecutor {

    private final static double FEE_RATE = 0.02;
    private final static double GST_RATE = 0.18;

    private final PaymentServiceClient paymentServiceClient;
    private final SettlementRepository settlementRepository;
    private final SettlementPaymentRepository settlementPaymentRepository;
    private final MerchantServiceClient merchantServiceClient;
    private final BankTransferProcessor bankTransferProcessor;
    // TODO: publisher inside it's own db
    private final OutboxEventPublisher outboxEventPublisher;

    @Transactional
    public void processForMerchant(UUID merchantId, Instant settlementDate) {

        List<PaymentSettlementView> unsettledPayments = paymentServiceClient.findUnsettledCaptured(merchantId);
        if (unsettledPayments.isEmpty()) return;

        log.info("Processing {} unsettled payments for merchantId: {} on dat: {}", unsettledPayments.size(), merchantId, settlementDate);
        Integer grossAmount = unsettledPayments.stream()
                .map(PaymentSettlementView::amountUnits)
                .reduce(Integer::sum)
                .orElse(0);

        Money gross = Money.of(grossAmount, unsettledPayments.getFirst().currency());

        long fee = Math.round(gross.getAmount() * FEE_RATE);
        long gst = Math.round(fee * GST_RATE);

        Money feeAmount = Money.of(fee, gross.getCurrency());
        Money gstAmount = Money.of(gst, gross.getCurrency());
        Money netAmount = gross.subtract(feeAmount).subtract(gstAmount);

        Settlement settlement = Settlement.builder()
                .merchantId(merchantId)
                .grossAmount(gross)
                .gstAmount(gstAmount)
                .feeAmount(feeAmount)
                .netAmount(netAmount)
                .status(SettlementStatus.INITIATED)
                .build();

        settlementRepository.save(settlement);

        try {


            List<SettlementPayment> links = new ArrayList<>();

            for (PaymentSettlementView payment : unsettledPayments) {
                links.add(SettlementPayment.builder()
                        .id(new SettlementPaymentId(settlement.getId(), payment.paymentId()))
                        .settlement(settlement)
                        .build()
                );
            }

            settlementPaymentRepository.saveAll(links);

//            List<UUID> paymentIds = unsettledPayments.stream()
//                    .map(PaymentSettlementView::paymentId)
//                    .toList();
//            paymentServiceClient.markSettled(paymentIds);

            SettlementBankDetails settlementBankDetails = merchantServiceClient.getSettlementBankDetails(merchantId);
            // call the bankTransferService to transfer the net amount to merchant settlement bank details

            BankTransferResult bankTransferResult = bankTransferProcessor.initiate(settlement.getId(), merchantId, netAmount,
                    settlementBankDetails.accountNumber(), settlementBankDetails.ifsc());

            settlement.setStatus(SettlementStatus.TRANSFER_PENDING);
            settlement.setBankReference(bankTransferResult.registrationRef());

            settlementRepository.save(settlement);
        }catch (Exception e) {
            log.error("Settlement Failed for settlementId: {} on date: {}", settlement.getId(), settlementDate);
            settlement.setStatus(SettlementStatus.FAILED);
            settlementRepository.save(settlement);

        }


    }

    public void resolveTransfer(UUID settlementId,
                                String errorCode, String errorDescription) {

        Settlement settlement = settlementRepository.findById(settlementId)
                .orElseThrow(() -> new ResourceNotFoundException("SETTLEMENT", "settlement not found id: " + settlementId));

        if (settlement.getStatus() != SettlementStatus.TRANSFER_PENDING) {
            log.info("Settlement resolve, skipping for id: {}", settlement.getId());
            return;
        }

        if (errorCode == null) {
            settlement.setStatus(SettlementStatus.PROCESSED);
            settlement.setProcessedAt(Instant.now());
            settlementRepository.save(settlement);

            List<SettlementPayment> settlementPayments = settlementPaymentRepository.findBySettlement(settlement);
            List<UUID> paymentIds = settlementPayments.stream()
                    .map(SettlementPayment::getId)
                    .map(SettlementPaymentId::getPaymentId)
                    .toList();
            paymentServiceClient.markSettled(paymentIds);

            log.info("Settlement Processed  successfully, settlementId: {}", settlementId);
            outboxEventPublisher.publish(EventAggregateType.SETTLEMENT, settlementId,
                    "SETTLEMENT_PROCESSED", Map.of(
                            "settlement", settlementId,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmount(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        } else { // failed
            settlement.setStatus(SettlementStatus.FAILED);
            settlement.setFailureReason(errorCode + ": " + errorDescription);
            settlementRepository.save(settlement);
            log.info("Settlement Failed, settlementId: {}", settlementId);
            outboxEventPublisher.publish(EventAggregateType.SETTLEMENT, settlementId,
                    "SETTLEMENT_FAILED", Map.of(
                            "settlement", settlementId,
                            "merchantId", settlement.getMerchantId(),
                            "status", settlement.getStatus().name(),
                            "settlementAmount", settlement.getNetAmount().getAmount(),
                            "settlementCurrency", settlement.getNetAmount().getCurrency()
                    ));
        }

    }


}

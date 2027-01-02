package com.razorpay.merchant_service.service.impl;

import com.razorpay.common_lib.dto.SettlementBankDetails;
import com.razorpay.common_lib.dto.WebhookTarget;
import com.razorpay.common_lib.enums.MerchantStatus;
import com.razorpay.common_lib.exception.ResourceNotFoundException;
import com.razorpay.merchant_service.api.MerchantLookupService;
import com.razorpay.merchant_service.entity.Merchant;
import com.razorpay.merchant_service.repository.MerchantRepository;
import com.razorpay.merchant_service.repository.WebhookConfigRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class MerchantLookupServiceImpl implements MerchantLookupService {

    WebhookConfigRepository mechantWebhookConfigRepository;
    MerchantRepository merchantRepository;

    BytesEncryptor bytesEncryptor;

    @Override
    public List<WebhookTarget> getActiveConfigsForEvent(UUID merchantId, String eventType) {
        return mechantWebhookConfigRepository.findByMerchant_IdAndEnabledTrue(merchantId)
                .stream()
                .filter(config -> config.isSubscribedTo(eventType))
                .map(config -> {
                    byte[] decryptedTarget = bytesEncryptor.decrypt(config.getWebhookSecretHash().getBytes(StandardCharsets.UTF_8));
                    return new WebhookTarget(config.getId(), config.getTargetUrl(),
                            new String(decryptedTarget, StandardCharsets.UTF_8));
                })
                .toList();
    }

    @Override
    public List<UUID> listActiveMerchantIds() {
        return merchantRepository.findByMerchantStatus(MerchantStatus.ACTIVE)
                .stream()
                .map(merchant -> merchant.getId())
                .toList();
    }

    @Override
    public SettlementBankDetails getSettlementBankDetails(UUID merchantId) {
        Merchant merchant = merchantRepository.findById(merchantId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("MERCHANT", "Merchant not found with id: " + merchantId)
                );

        return new SettlementBankDetails(merchant.getSettlementBankAccount(),
                merchant.getSettlementBankIfsc(),
                merchant.getSettlementAccountHolderName());
    }
}

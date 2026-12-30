package com.razorpay.vault_service.service.impl;


import com.razorpay.common_lib.dto.PaymentProcessorRequest;
import com.razorpay.common_lib.dto.PaymentProcessorResponse;
import com.razorpay.common_lib.entity.Money;
import com.razorpay.common_lib.enums.CardBrand;
import com.razorpay.common_lib.exception.ResourceNotFoundException;
import com.razorpay.common_lib.util.RandomizerUtil;
import com.razorpay.vault_service.config.VaultEncryptionConfig;
import com.razorpay.vault_service.dto.request.TokenizeRequest;
import com.razorpay.vault_service.dto.response.TokenizeResponse;
import com.razorpay.vault_service.entity.CardToken;
import com.razorpay.vault_service.entity.VaultCard;
import com.razorpay.vault_service.processor.CardPaymentProcessor;
import com.razorpay.vault_service.repository.CardTokenRepository;
import com.razorpay.vault_service.repository.VaultCardRepository;
import com.razorpay.vault_service.service.VaultService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.encrypt.BytesEncryptor;
import org.springframework.security.crypto.keygen.KeyGenerators;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class VaultServiceImpl implements VaultService {

    CardTokenRepository cardTokenRepository;
    VaultCardRepository vaultCardRepository;
    BytesEncryptor dekEncrypter;
    CardPaymentProcessor cardPaymentProcessor;
    
    
    @Override
    @Transactional
    public TokenizeResponse tokenize(TokenizeRequest request, UUID merchantId) {
        String lastFour = request.pan().substring(request.pan().length()-4);
        String bin = request.pan().substring(0, 6);
        CardBrand cardBrand = detectBrand(request.pan());

        byte[] dek = KeyGenerators.secureRandom(32).generateKey();
        byte[] encryptedPan = VaultEncryptionConfig.panEncryptor(dek)
                .encrypt(request.pan().getBytes(StandardCharsets.UTF_8));

        byte[] encryptDek = dekEncrypter.encrypt(dek);

        VaultCard vaultCard = VaultCard.builder()
                .cardHolderName(request.cardHolderName())
                .bin(bin)
                .brand(cardBrand)
                .expiryMonth(request.expiryMonth())
                .expiryYear(request.expiryYear())
                .lastFour(lastFour)
                .encryptedDek(encryptDek)
                .encryptedPan(encryptedPan)
                .build();

        vaultCard = vaultCardRepository.save(vaultCard);
        String token = "tok_" + RandomizerUtil.randomBase64(32);


        CardToken cardToken = CardToken.builder()
                .vaultCard(vaultCard)
                .customer(request.customerId())
                .merchantId(merchantId)
                .token(token)
                .build();

        return new TokenizeResponse(token, lastFour, cardBrand,
                request.expiryMonth(), request.expiryYear());
    }

    @Override
    @Transactional
    public PaymentProcessorResponse charge(UUID paymentId, String token, Money amount, Map<String, Object> methodDetails) {

        CardToken cardToken = cardTokenRepository.findByTokenAndRevokedAtIsNull(token)
                .orElseThrow(() -> new ResourceNotFoundException("CARD_TOKEN_NOT_FOUND", "Card with Token " + token + " not found"));

        VaultCard vaultCard = cardToken.getVaultCard();
        byte[] panBytes = null;

        try {
            byte[] dek = dekEncrypter.decrypt(vaultCard.getEncryptedDek());
            panBytes = VaultEncryptionConfig.panEncryptor(dek).decrypt(vaultCard.getEncryptedPan());

            String pan = new String(panBytes, StandardCharsets.UTF_8);
            String expiry = vaultCard.getExpiryMonth() + "/" + vaultCard.getExpiryYear();

            PaymentProcessorRequest paymentProcessorRequest = PaymentProcessorRequest
                    .card(paymentId, pan, expiry, amount, methodDetails);

            PaymentProcessorResponse response = cardPaymentProcessor.charge(paymentProcessorRequest).get(5, TimeUnit.SECONDS);
            log.info("Vault charge registered, token: {}**** ", token.substring(0, 4));


            return response;
        } catch (Exception e) {
            log.warn("Vault charge couldn't register, token: {}**** ", token.substring(0, 4));
            return new PaymentProcessorResponse.Failure("VAULT_CHARGE_FAILED", "Vault change failed");
        } finally {
            if (panBytes != null)
                Arrays.fill(panBytes, (byte) 0);
        }
    }

    private CardBrand detectBrand(String pan) {

        if (pan.startsWith("4")) return CardBrand.VISA;
        if (pan.startsWith("5") || pan.startsWith("2")) return CardBrand.MASTERCARD;
        if (pan.startsWith("37") || pan.startsWith("34")) return CardBrand.AMEX;
        return CardBrand.RUPAY;
    }
}

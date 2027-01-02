package com.razorpay.payment_service.config;


import com.razorpay.common_lib.enums.PaymentMethod;
import com.razorpay.payment_service.processor.PaymentProcessor;
import com.razorpay.payment_service.processor.strategy.CardPaymentProcessor;
import com.razorpay.payment_service.processor.strategy.NetBankingPaymentProcessor;
import com.razorpay.payment_service.processor.strategy.UpiPaymentProcessor;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class PaymentProcessorConfig {

    CardPaymentProcessor cardPaymentProcessor;
    NetBankingPaymentProcessor netBankingPaymentProcessor;
    UpiPaymentProcessor upiPaymentProcessor;


    @Bean
    public Map<PaymentMethod, PaymentProcessor> paymentProcessorMap() {
        return Map.of(
                PaymentMethod.CARD, cardPaymentProcessor,
                PaymentMethod.UPI, upiPaymentProcessor,
                PaymentMethod.NETBANKING, netBankingPaymentProcessor
        );
    }
}

package com.razorpay.operations_service.settlement;

import com.razorpay.common_lib.entity.Money;
import com.razorpay.common_lib.util.RandomizerUtil;
import com.razorpay.operations_service.settlement.dto.BankTransferResult;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Component
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class BankTransferProcessorImpl implements BankTransferProcessor{

    private final String TXN_PREFIX = "TXN_";

    @Override
    public BankTransferResult initiate(UUID settlementId, UUID merchantId, Money amount, String bankAccount, String ifsc) {

        // Call the bank API

        String registrationRef = TXN_PREFIX + RandomizerUtil.randomBase64(12);
        log.info("Bank Transfer call completed for settlement: {}, registration: {}",
                settlementId, registrationRef);
        return new BankTransferResult(registrationRef);
    }
}

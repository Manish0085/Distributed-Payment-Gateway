package com.razorpay.operations_service.settlement;


import com.razorpay.common_lib.enums.SettlementStatus;
import com.razorpay.common_lib.util.RandomizerUtil;
import com.razorpay.operations_service.entity.Settlement;
import com.razorpay.operations_service.repository.SettlementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class BankSettlementCallbackSimulator {

    private final SettlementRepository settlementRepository;
    private final SettlementTransactionExecutor settlementTransactionExecutor;
    private final String UTR_PREFIX = "UTR_";

    @Scheduled(fixedDelayString = "60000")
    @SchedulerLock(name = "operations-service-bank-settlement-simulator", lockAtMostFor = "2h", lockAtLeastFor = "1m")
    public void process() {
        List<Settlement> settlements = settlementRepository.findByStatus(SettlementStatus.TRANSFER_PENDING);

        if (settlements.isEmpty()){
            return;
        }

        for (Settlement settlement: settlements) {
            simulateCallback(settlement);
        }
    }

    private void simulateCallback(Settlement settlement) {
        log.info("Initiating settlement callback for settlementId: {}", settlement.getId());
        String utrNumber = UTR_PREFIX + RandomizerUtil.randomBase64(12);
        settlementTransactionExecutor.resolveTransfer(settlement.getId(), null, null);

    }


}

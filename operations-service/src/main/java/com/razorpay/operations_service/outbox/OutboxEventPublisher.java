package com.razorpay.operations_service.outbox;


import com.razorpay.common_lib.entity.OutboxEvent;
import com.razorpay.common_lib.enums.EventAggregateType;
import com.razorpay.operations_service.repository.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OutboxEventPublisher {

    private final OutboxEventRepository outboxEventRepository;

    public void publish(EventAggregateType aggregateType, UUID aggregateId, String eventType,
                        Map<String, Object> payload) {

        OutboxEvent event = OutboxEvent.builder()
                .aggregateId(aggregateId)
                .aggregateType(aggregateType)
                .evenType(eventType)
                .payload(payload)
                .build();

        outboxEventRepository.save(event);
    }
}

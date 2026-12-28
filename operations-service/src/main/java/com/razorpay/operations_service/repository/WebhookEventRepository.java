package com.razorpay.operations_service.repository;


import com.razorpay.common_lib.enums.WebhookEventStatus;
import com.razorpay.operations_service.entity.WebhookEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface WebhookEventRepository extends JpaRepository<WebhookEvent, UUID> {


    List<WebhookEvent> findByStatusAndNextRetryAtBefore(WebhookEventStatus pending, Instant now);
}

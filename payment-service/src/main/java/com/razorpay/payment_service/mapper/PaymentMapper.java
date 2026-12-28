package com.razorpay.payment_service.mapper;


import com.razorpay.payment_service.dto.response.PaymentResponse;
import com.razorpay.payment_service.entity.Payment;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PaymentMapper {

    PaymentResponse toResponse(Payment payment);


}

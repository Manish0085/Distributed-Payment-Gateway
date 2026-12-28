package com.razorpay.merchant_service.mapper;


import com.razorpay.merchant_service.dto.response.ApiKeyCreateResponse;
import com.razorpay.merchant_service.dto.response.ApiKeyResponse;
import com.razorpay.merchant_service.entity.ApiKey;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ApiKeyMapper {

    ApiKeyResponse toResponse(ApiKey apiKey);
    ApiKeyCreateResponse toApiKeyCreateResponse(ApiKey apiKey);
}

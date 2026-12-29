package com.razorpay.merchant_service.security;


import com.razorpay.common_lib.idempotency.IdempotencyFilter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class WebSecurityConfig {


    static String[] JWT_ROUTES = {
            "/v1/auth/**", "/v1/merchants/**", "/v1/admin/**", "/actuator/**", "/webhook/**"
    };

    static String[] API_KEY_ROUTES = {
            "/v1/orders/**", "/v1/payments/**", "/v1/vault/**"
    };

    IdempotencyFilter idempotencyFilter;



    @Bean
    public PasswordEncoder passwordEncoder () {
        return new BCryptPasswordEncoder();
    }


}

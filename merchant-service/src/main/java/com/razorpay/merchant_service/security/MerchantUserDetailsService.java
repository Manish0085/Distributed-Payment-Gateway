package com.razorpay.merchant_service.security;


import com.razorpay.common_lib.exception.ResourceNotFoundException;
import com.razorpay.merchant_service.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MerchantUserDetailsService implements org.springframework.security.core.userdetails.UserDetailsService {

    private final AppUserRepository appUserRepository;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {

        return appUserRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("APPUSER_NOT_FOUND", "App User with email " + email + " not found"));
    }
}

package com.flowzone.auth.internal.service;

import com.flowzone.auth.internal.dto.EmailRequest;
import com.flowzone.auth.internal.dto.OtpRequest;

public interface OtpService {
    void sendOtp(String email, String keyPrefix);
    void validateOtp(String email, String otp, String keyPrefix);
    void deleteOtp(String email, String keyPrefix);
    void validEmailBeforePersist(String email);
    void sortTypeForSendOtp(EmailRequest request);
    void sortTypeForVerifyOtp(OtpRequest request);
}

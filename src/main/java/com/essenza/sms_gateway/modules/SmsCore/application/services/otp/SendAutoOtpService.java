package com.essenza.sms_gateway.modules.SmsCore.application.services.otp;

import com.essenza.sms_gateway.modules.SmsCore.application.input.otp.SendAutoOtpUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendAutoOtpService implements SendAutoOtpUseCase {

    private final OtpService otpService;

    @Override
    public OtpSendResult sendAutoGenerate(String phoneNumber, String message, Integer expirationMinutes, String cuenta) {
        return otpService.sendAutoGenerate(phoneNumber, message, expirationMinutes, cuenta);
    }
}

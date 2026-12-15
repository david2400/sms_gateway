package com.essenza.sms_gateway.modules.SmsCore.application.services.otp;

import com.essenza.sms_gateway.modules.SmsCore.application.input.otp.SendCustomOtpUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.SendOtpRequest;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendCustomOtpService implements SendCustomOtpUseCase {

    private final OtpService otpService;

    @Override
    public OtpSendResult send(SendOtpRequest request, String idempotencyKey) {
        return otpService.send(request, idempotencyKey);
    }
}

package com.essenza.sms_gateway.modules.SmsCore.application.services.otp;

import com.essenza.sms_gateway.modules.SmsCore.application.input.otp.SendDefaultOtpUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.OtpService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendDefaultOtpService implements SendDefaultOtpUseCase {

    private static final String DEFAULT_MESSAGE = "Tu código de verificación es: {OTP}. Válido por 5 minutos.";

    private final OtpService otpService;

    @Override
    public OtpSendResult sendWithDefaultMessage(String phoneNumber, String cuenta) {
        return otpService.sendAutoGenerate(phoneNumber, DEFAULT_MESSAGE, 5, cuenta);
    }
}

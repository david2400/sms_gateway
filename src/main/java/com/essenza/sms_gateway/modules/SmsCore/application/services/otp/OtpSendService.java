package com.essenza.sms_gateway.modules.SmsCore.application.services.otp;

import com.essenza.sms_gateway.modules.SmsCore.application.input.otp.SendOtpUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.routing.SmsAvailabilityUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.otp.SendAutoOtpUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.otp.SendCustomOtpUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.otp.SendDefaultOtpUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.routing.CheckSmsAvailabilityUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.routing.GetPrimarySmsProviderUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.SendOtpRequest;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.MessageType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OtpSendService implements SendOtpUseCase, SmsAvailabilityUseCase {

    private final SendCustomOtpUseCase customOtp;
    private final SendAutoOtpUseCase autoOtp;
    private final SendDefaultOtpUseCase defaultOtp;
    private final CheckSmsAvailabilityUseCase availability;
    private final GetPrimarySmsProviderUseCase primaryProvider;

    @Override
    public OtpSendResult send(SendOtpRequest request, String idempotencyKey) {
        return customOtp.send(request, idempotencyKey);
    }

    @Override
    public OtpSendResult sendAutoGenerate(String phoneNumber, String message, Integer expirationMinutes, String cuenta) {
        return autoOtp.sendAutoGenerate(phoneNumber, message, expirationMinutes, cuenta);
    }

    @Override
    public OtpSendResult sendWithDefaultMessage(String phoneNumber, String cuenta) {
        return defaultOtp.sendWithDefaultMessage(phoneNumber, cuenta);
    }

    @Override
    public boolean isAvailable(MessageType type) {
        return availability.isAvailable(type);
    }

    @Override
    public Optional<String> primaryProvider(MessageType type) {
        return primaryProvider.primaryProvider(type);
    }
}

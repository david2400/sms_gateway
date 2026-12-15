package com.essenza.sms_gateway.modules.SmsCore.application.input.otp;

import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;

public interface SendAutoOtpUseCase {

    OtpSendResult sendAutoGenerate(String phoneNumber, String message, Integer expirationMinutes, String cuenta);
}

package com.essenza.sms_gateway.modules.SmsCore.application.input.otp;

import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;

public interface SendDefaultOtpUseCase {

    OtpSendResult sendWithDefaultMessage(String phoneNumber, String cuenta);
}

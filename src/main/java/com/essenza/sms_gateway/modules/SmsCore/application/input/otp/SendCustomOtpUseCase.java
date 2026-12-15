package com.essenza.sms_gateway.modules.SmsCore.application.input.otp;

import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.SendOtpRequest;

public interface SendCustomOtpUseCase {

    OtpSendResult send(SendOtpRequest request, String idempotencyKey);
}

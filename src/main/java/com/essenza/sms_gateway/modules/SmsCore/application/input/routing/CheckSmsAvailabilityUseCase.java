package com.essenza.sms_gateway.modules.SmsCore.application.input.routing;

import com.essenza.sms_gateway.shared.common.sms.model.MessageType;

public interface CheckSmsAvailabilityUseCase {

    boolean isAvailable(MessageType type);
}

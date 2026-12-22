package com.essenza.sms_gateway.modules.Mock.application.input.sms;

import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsRequest;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;

/**
 * Envío de SMS solo por cuentas MOCK (ruta MOCK + tipo en BD).
 */
public interface MockSendSmsUseCase {

    DispatchResult send(SendSmsRequest request, String idempotencyKey);
}

package com.essenza.sms_gateway.modules.Go4Clients.application.input.sms;

import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsRequest;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;

/**
 * Envío individual solo por cuentas de Go4Clients (ruta GO4CLIENTS + tipo en BD), con reintentos y log.
 */
public interface Go4ClientsSendSmsUseCase {

    DispatchResult send(SendSmsRequest request, String idempotencyKey);
}

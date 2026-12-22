package com.essenza.sms_gateway.modules.SmsCore.application.input.sms;

import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsRequest;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;

/**
 * Envío por el endpoint central: la ruta (proveedor, NULL) decide cuentas y proveedores.
 */
public interface SendSmsUseCase {

    DispatchResult send(SendSmsRequest request, String idempotencyKey);
}

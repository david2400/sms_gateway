package com.essenza.sms_gateway.shared.common.sms.spi;

import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsRequest;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;
import com.essenza.sms_gateway.shared.common.sms.model.SmsDispatch;

/** Fachada compartida para enviar SMS por un proveedor específico sin conocer SmsCore. */
public interface ProviderSmsDispatchSpi {

    DispatchResult send(String providerCode, SmsDispatch message);

    DispatchResult send(String providerCode, SendSmsRequest request, String idempotencyKey);
}

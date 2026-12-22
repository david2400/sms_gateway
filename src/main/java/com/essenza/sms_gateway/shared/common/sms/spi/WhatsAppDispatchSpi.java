package com.essenza.sms_gateway.shared.common.sms.spi;

import com.essenza.sms_gateway.shared.common.sms.dto.SendWhatsAppRequest;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;

/** Fachada compartida para enviar WhatsApp por el motor central o un proveedor específico. */
public interface WhatsAppDispatchSpi {

    DispatchResult send(SendWhatsAppRequest request, String idempotencyKey, String providerCode);
}

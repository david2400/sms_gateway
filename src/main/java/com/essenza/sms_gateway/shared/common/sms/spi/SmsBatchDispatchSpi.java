package com.essenza.sms_gateway.shared.common.sms.spi;

import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsBatchRequest;
import com.essenza.sms_gateway.shared.common.sms.dto.SmsBatchResponse;

/** Fachada compartida para envíos masivos por el motor central o un proveedor específico. */
public interface SmsBatchDispatchSpi {

    default SmsBatchResponse send(SendSmsBatchRequest request) {
        return send(request, null);
    }

    SmsBatchResponse send(SendSmsBatchRequest request, String providerCode);
}

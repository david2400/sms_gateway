package com.essenza.sms_gateway.modules.INALAMBRIA.application.input.batch;

import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsBatchRequest;
import com.essenza.sms_gateway.shared.common.sms.dto.SmsBatchResponse;

/**
 * Envío masivo solo por cuentas de Inalambria (ruta INALAMBRIA + tipo), con la API masiva nativa.
 */
public interface InalambriaSendBatchUseCase {

    SmsBatchResponse send(SendSmsBatchRequest request);
}

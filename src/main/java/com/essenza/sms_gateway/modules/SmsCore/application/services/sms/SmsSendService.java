package com.essenza.sms_gateway.modules.SmsCore.application.services.sms;

import com.essenza.sms_gateway.modules.SmsCore.application.input.sms.SendSmsUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.services.sms.SmsDispatchFactory;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SendSmsRequest;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.DispatchChannel;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.DispatchResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsBatchDispatchService;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsDispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Casos de uso de envío. Sin {@code @Transactional}: el log hace sus propias
 * transacciones cortas para no mantener una conexión abierta durante el HTTP.
 * Sin {@code @Retry}: los reintentos los controla el motor ({@link SmsDispatchService}, {@link SmsBatchDispatchService}).
 */
@Service
@RequiredArgsConstructor
public class SmsSendService implements SendSmsUseCase {

    private final SmsDispatchService dispatchService;
    private final SmsDispatchFactory dispatchFactory;

    @Override
    public DispatchResult send(SendSmsRequest request, String idempotencyKey) {
        return dispatchService.dispatch(dispatchFactory.create(request, idempotencyKey, true), DispatchChannel.CENTRAL, null);
    }
}

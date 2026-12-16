package com.essenza.sms_gateway.modules.SmsCore.application.services.sms;

import com.essenza.sms_gateway.modules.SmsCore.application.input.sms.SendSmsByProviderUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SendSmsRequest;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.DispatchChannel;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.DispatchResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.SmsDispatch;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsDispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendSmsByProviderService implements SendSmsByProviderUseCase {

    private final SmsDispatchService dispatchService;
    private final SmsDispatchFactory dispatchFactory;

    @Override
    public DispatchResult send(String providerCode, SmsDispatch message) {
        requireProvider(providerCode);
        return dispatchService.dispatch(message, DispatchChannel.PROVEEDOR, providerCode);
    }

    @Override
    public DispatchResult send(String providerCode, SendSmsRequest request, String idempotencyKey) {
        requireProvider(providerCode);
        return dispatchService.dispatch(dispatchFactory.create(request, idempotencyKey, false),
                DispatchChannel.PROVEEDOR, providerCode);
    }

    private static void requireProvider(String providerCode) {
        if (providerCode == null || providerCode.isBlank()) {
            throw new IllegalArgumentException("providerCode es obligatorio para el envío por proveedor");
        }
    }
}

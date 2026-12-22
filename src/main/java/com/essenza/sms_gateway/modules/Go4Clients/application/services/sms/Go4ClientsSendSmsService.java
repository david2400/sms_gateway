package com.essenza.sms_gateway.modules.Go4Clients.application.services.sms;

import com.essenza.sms_gateway.modules.Go4Clients.application.input.sms.Go4ClientsSendSmsUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsProvider;
import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsRequest;
import com.essenza.sms_gateway.shared.common.sms.spi.ProviderSmsDispatchSpi;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class Go4ClientsSendSmsService implements Go4ClientsSendSmsUseCase {

    private final ProviderSmsDispatchSpi sendSmsByProvider;

    @Override
    public DispatchResult send(SendSmsRequest request, String idempotencyKey) {
        // Texto directo o plantilla + variables: lo resuelve SmsCore (validación estricta de variables)
        return sendSmsByProvider.send(Go4ClientsProvider.CODE, request, idempotencyKey);
    }

}

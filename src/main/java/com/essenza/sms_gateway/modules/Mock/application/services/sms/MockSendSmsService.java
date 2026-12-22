package com.essenza.sms_gateway.modules.Mock.application.services.sms;

import com.essenza.sms_gateway.modules.Mock.application.input.sms.MockSendSmsUseCase;
import com.essenza.sms_gateway.modules.Mock.domain.model.MockProvider;
import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsRequest;
import com.essenza.sms_gateway.shared.common.sms.spi.ProviderSmsDispatchSpi;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MockSendSmsService implements MockSendSmsUseCase {

    private final ProviderSmsDispatchSpi sendSmsByProvider;

    @Override
    public DispatchResult send(SendSmsRequest request, String idempotencyKey) {
        // Texto directo o plantilla + variables: lo resuelve SmsCore (validación estricta de variables)
        return sendSmsByProvider.send(MockProvider.CODE, request, idempotencyKey);
    }

}

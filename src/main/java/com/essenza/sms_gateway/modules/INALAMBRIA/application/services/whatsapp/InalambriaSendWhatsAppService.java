package com.essenza.sms_gateway.modules.INALAMBRIA.application.services.whatsapp;

import com.essenza.sms_gateway.modules.INALAMBRIA.application.input.whatsapp.InalambriaSendWhatsAppUseCase;
import com.essenza.sms_gateway.modules.INALAMBRIA.domain.model.InalambriaProvider;
import com.essenza.sms_gateway.shared.common.sms.dto.SendWhatsAppRequest;
import com.essenza.sms_gateway.shared.common.sms.spi.WhatsAppDispatchSpi;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InalambriaSendWhatsAppService implements InalambriaSendWhatsAppUseCase {

    private final WhatsAppDispatchSpi sendWhatsApp;

    @Override
    public DispatchResult send(SendWhatsAppRequest request, String idempotencyKey) {
        return sendWhatsApp.send(request, idempotencyKey, InalambriaProvider.CODE);
    }
}

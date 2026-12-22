package com.essenza.sms_gateway.modules.INALAMBRIA.application.services.sms;

import com.essenza.sms_gateway.modules.INALAMBRIA.application.input.sms.InalambriaSendSmsUseCase;
import com.essenza.sms_gateway.modules.INALAMBRIA.domain.dto.sms.InalambriaSendSmsRequest;
import com.essenza.sms_gateway.modules.INALAMBRIA.domain.model.InalambriaSmsOptions;
import com.essenza.sms_gateway.modules.INALAMBRIA.domain.model.InalambriaProvider;
import com.essenza.sms_gateway.shared.common.sms.spi.ProviderSmsDispatchSpi;
import com.essenza.sms_gateway.shared.common.sms.spi.SmsContentResolutionSpi;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;
import com.essenza.sms_gateway.shared.common.sms.model.SmsDispatch;
import com.essenza.sms_gateway.shared.common.sms.model.ResolvedContent;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Traduce el request propio de Inalambria al mensaje canónico y lo envía por el
 * motor de SmsCore con la ruta (INALAMBRIA, tipo): 3 intentos por cuenta, solo cuentas de Inalambria.
 */
@Service
@RequiredArgsConstructor
public class InalambriaSendSmsService implements InalambriaSendSmsUseCase {

    private final ProviderSmsDispatchSpi sendSmsByProvider;
    private final SmsContentResolutionSpi contentResolver;

    @Override
    public DispatchResult send(InalambriaSendSmsRequest request, String idempotencyKey) {
        ResolvedContent content = contentResolver.resolve(request.getMessage(), request.getPlantilla(),
                request.getVariables(), request.getTipoMensaje());
        SmsDispatch.SmsDispatchBuilder builder = SmsDispatch.builder()
                .to(request.getTo())
                .countryCode(request.getCountryCode() != null ? request.getCountryCode() : "57")
                .text(content.text())
                .type(content.type())
                .templateCode(content.templateCode())
                .sender(request.getShortCode() == null || request.getShortCode().isBlank() ? null : request.getShortCode().trim())
                .accountCode(request.getCuenta())
                .idempotencyKey(idempotencyKey == null || idempotencyKey.isBlank() ? null : idempotencyKey.trim());

        if (request.getTemplateId() != null) {
            builder.providerOption(InalambriaSmsOptions.OPT_TEMPLATE_ID, String.valueOf(request.getTemplateId()));
        }
        if (request.getMessagePattern() != null) {
            builder.providerOption(InalambriaSmsOptions.OPT_MESSAGE_PATTERN, request.getMessagePattern());
        }
        if (request.getFlashSms() != null) {
            builder.providerOption(InalambriaSmsOptions.OPT_FLASH_SMS, String.valueOf(request.getFlashSms()));
        }
        if (request.getUrl() != null) {
            builder.providerOption(InalambriaSmsOptions.OPT_URL, request.getUrl());
        }

        return sendSmsByProvider.send(InalambriaProvider.CODE, builder.build());
    }
}

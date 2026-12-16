package com.essenza.sms_gateway.modules.SmsCore.application.services.sms;

import com.essenza.sms_gateway.modules.SmsCore.application.input.content.ResolveSmsContentUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.sms.SendSmsBatchUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SendSmsBatchRequest;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SmsBatchResponse;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SmsEnvioResponse;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.DispatchChannel;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.DispatchResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.SmsDispatch;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.contenido.ResolvedContent;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsBatchDispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SendSmsBatchService implements SendSmsBatchUseCase {

    private final SmsBatchDispatchService batchDispatchService;
    private final ResolveSmsContentUseCase contentResolver;

    /**
     * Valida y genera el texto de TODOS los destinatarios antes de enviar; luego un envío del motor por
     * destinatario (lotes nativos si el proveedor del paso los soporta).
     */
    @Override
    public SmsBatchResponse send(SendSmsBatchRequest request, String providerCode) {
        List<SendSmsBatchRequest.Destinatario> destinations = request.getDestinations();
        List<Map<String, String>> perDestination = destinations.stream()
                .map(SendSmsBatchRequest.Destinatario::getVariables).toList();
        ResolvedContent content = contentResolver.resolveBatch(request.getMessage(), request.getPlantilla(),
                request.getVariables(), perDestination, request.getTipoMensaje());
        SmsDispatchFactory.requireSms(content);

        List<SmsDispatch> messages = new ArrayList<>(destinations.size());
        for (int i = 0; i < destinations.size(); i++) {
            SendSmsBatchRequest.Destinatario d = destinations.get(i);
            messages.add(SmsDispatch.builder()
                    .to(d.getTo())
                    .countryCode(d.getCountryCode() != null ? d.getCountryCode() : SmsDispatchFactory.DEFAULT_COUNTRY)
                    .text(content.texts().get(i))
                    .type(content.type())
                    .sender(request.getSender())
                    .accountCode(request.getCuenta())
                    .templateCode(content.templateCode())
                    .build());
        }

        String loteId = UUID.randomUUID().toString();
        boolean central = providerCode == null || providerCode.isBlank();
        List<DispatchResult> results = batchDispatchService.dispatch(messages, content.type(),
                central ? DispatchChannel.CENTRAL : DispatchChannel.PROVEEDOR,
                central ? null : providerCode, central ? request.getProveedor() : null, request.getCuenta(), loteId);

        List<SmsEnvioResponse> resultados = results.stream().map(SmsEnvioResponse::from).toList();
        int enviados = (int) results.stream().filter(DispatchResult::isSent).count();
        return SmsBatchResponse.builder()
                .loteId(loteId)
                .plantilla(content.templateCode())
                .total(resultados.size())
                .enviados(enviados)
                .fallidos(resultados.size() - enviados)
                .resultados(resultados)
                .build();
    }
}

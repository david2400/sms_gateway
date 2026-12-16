package com.essenza.sms_gateway.modules.SmsCore.application.services.sms;

import com.essenza.sms_gateway.modules.SmsCore.application.input.content.ResolveSmsContentUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SendSmsRequest;
import com.essenza.sms_gateway.modules.SmsCore.domain.exception.SmsContenidoException;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.MessageType;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.SmsDispatch;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.contenido.ResolvedContent;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.DispatchPlanner;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SmsDispatchFactory {

    public static final String DEFAULT_COUNTRY = "57";

    private final ResolveSmsContentUseCase contentResolver;
    private final DispatchPlanner planner;

    public SmsDispatch create(SendSmsRequest request, String idempotencyKey, boolean central) {
        String route = blankToNull(request.getRuta());
        ResolvedContent content = contentResolver.resolve(request.getMessage(), request.getPlantilla(),
                request.getVariables(), typeFor(request, route));
        requireSms(content);
        return SmsDispatch.builder()
                .to(request.getTo())
                .countryCode(request.getCountryCode() != null ? request.getCountryCode() : DEFAULT_COUNTRY)
                .text(content.text())
                .type(content.type())
                .sender(request.getSender())
                .accountCode(request.getCuenta())
                .preferredProvider(central ? request.getProveedor() : null)
                .routeReference(route)
                .templateCode(content.templateCode())
                .idempotencyKey(blankToNull(idempotencyKey))
                .build();
    }

    /**
     * Tipo para resolver el contenido. Con {@code ruta} y sin {@code tipo_mensaje} se usa el tipo de la ruta (también con
     * plantilla). Si la ruta no existe o está inactiva: con texto directo se usa NORMAL solo para armar el mensaje y con
     * plantilla el tipo de la plantilla; el motor responde FALLIDO (RUTA_NO_ENCONTRADA / RUTA_INACTIVA) antes de
     * intentar cualquier envío.
     */
    private MessageType typeFor(SendSmsRequest request, String route) {
        if (request.getTipoMensaje() != null || route == null) {
            return request.getTipoMensaje();
        }
        boolean template = request.getPlantilla() != null && !request.getPlantilla().isBlank();
        return planner.routeType(route).orElse(template ? null : MessageType.NORMAL);
    }

    /** Los endpoints de SMS solo envían tipos de canal SMS (WhatsApp tiene su propio endpoint y payload). */
    public static void requireSms(ResolvedContent content) {
        if (content.type() != null && !content.type().isSms()) {
            throw SmsContenidoException.validacion("El tipo " + content.type() + " es de canal " + content.type().getCanal()
                    + "; use /v1/whatsapp/send");
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}

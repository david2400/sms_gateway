package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaDefinicionResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaPreviewResponse;

import java.util.Map;

/**
 * Consulta y previsualización de plantillas activas (para clientes que integran el envío).
 */
public interface ConsultarPlantillaUseCase {

    /** @throws com.essenza.sms_gateway.shared.common.sms.exception.SmsContenidoException si no existe */
    PlantillaDefinicionResponse describe(String code);

    /** Aplica las variables (misma validación estricta que el envío) sin enviar. */
    PlantillaPreviewResponse preview(String code, Map<String, String> variables);
}

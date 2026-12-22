package com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.PrevisualizarPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaPreviewResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.CompiledTemplate;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.RenderedSms;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.repository.PlantillaQueryPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.services.TemplateRenderer;
import com.essenza.sms_gateway.shared.common.sms.exception.SmsContenidoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class PrevisualizarPlantillaService implements PrevisualizarPlantillaUseCase {

    private final PlantillaQueryPort templates;
    private final TemplateRenderer renderer;

    @Override
    public PlantillaPreviewResponse preview(String code, Map<String, String> variables) {
        CompiledTemplate t = templates.findActive(code)
                .orElseThrow(() -> SmsContenidoException.noEncontrada(code.toUpperCase()));
        RenderedSms r = renderer.render(t, variables);
        return PlantillaPreviewResponse.builder()
                .plantilla(t.getCode())
                .version(t.getVersion())
                .tipoMensaje(t.getMessageType())
                .texto(r.getText())
                .longitud(r.getLength())
                .codificacion(r.getEncoding())
                .partes(r.getParts())
                .build();
    }
}

package com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.DescribirPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaDefinicionResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaVariableInfo;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.CompiledTemplate;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.repository.PlantillaQueryPort;
import com.essenza.sms_gateway.shared.common.sms.exception.SmsContenidoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DescribirPlantillaService implements DescribirPlantillaUseCase {

    private final PlantillaQueryPort templates;

    @Override
    public PlantillaDefinicionResponse describe(String code) {
        CompiledTemplate t = templates.findActive(code)
                .orElseThrow(() -> SmsContenidoException.noEncontrada(code.toUpperCase()));
        return PlantillaDefinicionResponse.builder()
                .codigo(t.getCode())
                .nombre(t.getName())
                .tipoMensaje(t.getMessageType())
                .version(t.getVersion())
                .contenido(t.getContent())
                .variables(t.getVariables().values().stream().map(v -> PlantillaVariableInfo.builder()
                        .nombre(v.getName())
                        .tipoDato(v.getDataType())
                        .obligatoria(v.isRequired() && (v.getDefaultValue() == null || v.getDefaultValue().isBlank()))
                        .longitudMax(v.getMaxLength())
                        .patron(v.getPattern())
                        .valorDefecto(v.getDefaultValue())
                        .descripcion(v.getDescription())
                        .build()).toList())
                .build();
    }
}

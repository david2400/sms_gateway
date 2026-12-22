package com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ConsultarPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.DescribirPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.PrevisualizarPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaDefinicionResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaPreviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConsultarPlantillaService implements ConsultarPlantillaUseCase {

    private final DescribirPlantillaUseCase describir;
    private final PrevisualizarPlantillaUseCase previsualizar;

    @Override
    public PlantillaDefinicionResponse describe(String code) {
        return describir.describe(code);
    }

    @Override
    public PlantillaPreviewResponse preview(String code, Map<String, String> variables) {
        return previsualizar.preview(code, variables);
    }
}

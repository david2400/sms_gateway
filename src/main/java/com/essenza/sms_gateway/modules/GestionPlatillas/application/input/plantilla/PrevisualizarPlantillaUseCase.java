package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaPreviewResponse;
import java.util.Map;

public interface PrevisualizarPlantillaUseCase {

    PlantillaPreviewResponse preview(String code, Map<String, String> variables);
}

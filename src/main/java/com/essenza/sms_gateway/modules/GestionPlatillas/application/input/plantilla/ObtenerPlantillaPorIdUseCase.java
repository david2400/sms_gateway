package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;

public interface ObtenerPlantillaPorIdUseCase {

    PlantillaResponse obtener(Long id);
}

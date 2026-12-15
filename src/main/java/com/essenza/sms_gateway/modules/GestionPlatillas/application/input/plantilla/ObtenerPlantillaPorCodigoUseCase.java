package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.PlantillaResponse;

public interface ObtenerPlantillaPorCodigoUseCase {

    PlantillaResponse obtenerPorCodigo(String codigo);
}

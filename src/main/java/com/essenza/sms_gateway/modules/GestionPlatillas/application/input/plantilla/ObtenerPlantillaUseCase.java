package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaRequest;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;

import java.util.List;

public interface ObtenerPlantillaUseCase {
    PlantillaResponse obtener(Long id);
    PlantillaResponse obtenerPorCodigo(String codigo);
}

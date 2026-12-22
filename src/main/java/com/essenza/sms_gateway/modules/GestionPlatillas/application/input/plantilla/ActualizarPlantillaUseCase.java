package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaRequest;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;

import java.util.List;

public interface ActualizarPlantillaUseCase {
    PlantillaResponse actualizar(Long id, PlantillaRequest request);
}

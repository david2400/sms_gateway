package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaRequest;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;

import java.util.List;

public interface CrearPlantillaUseCase {
    PlantillaResponse crear(PlantillaRequest request);
}

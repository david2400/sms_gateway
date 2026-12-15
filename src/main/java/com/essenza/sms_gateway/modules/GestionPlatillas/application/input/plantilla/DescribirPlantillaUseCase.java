package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.PlantillaDefinicionResponse;

public interface DescribirPlantillaUseCase {

    PlantillaDefinicionResponse describe(String code);
}

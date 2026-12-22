package com.essenza.sms_gateway.modules.GestionPlatillas.application.output.mapper;

import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaRequest;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.Plantilla;

/** Conversión entre DTOs de API y modelo de dominio de plantillas. */
public interface PlantillaApiMapperPort {

    Plantilla toModel(PlantillaRequest request);

    PlantillaResponse toResponse(Plantilla plantilla);
}

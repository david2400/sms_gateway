package com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ObtenerPlantillaPorIdUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.PlantillaResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.exception.PlantillaNoEncontradaException;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.ports.PlantillaAdminPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.outbound.mappers.PlantillaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ObtenerPlantillaPorIdService implements ObtenerPlantillaPorIdUseCase {

    private final PlantillaAdminPort plantillas;
    private final PlantillaMapper mapper;

    @Override
    public PlantillaResponse obtener(Long id) {
        return mapper.toResponse(plantillas.findById(id)
                .orElseThrow(() -> new PlantillaNoEncontradaException("No existe la plantilla " + id)));
    }
}

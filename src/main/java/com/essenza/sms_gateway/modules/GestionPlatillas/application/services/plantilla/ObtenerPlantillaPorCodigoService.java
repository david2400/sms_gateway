package com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ObtenerPlantillaPorCodigoUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.exception.PlantillaNoEncontradaException;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.repository.PlantillaAdminPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.services.CodigosPlantilla;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.mapper.PlantillaApiMapperPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ObtenerPlantillaPorCodigoService implements ObtenerPlantillaPorCodigoUseCase {

    private final PlantillaAdminPort plantillas;
    private final PlantillaApiMapperPort mapper;

    @Override
    public PlantillaResponse obtenerPorCodigo(String codigo) {
        String c = CodigosPlantilla.normalizar(codigo);
        return mapper.toResponse(plantillas.findByCodigo(c)
                .orElseThrow(() -> new PlantillaNoEncontradaException("No existe la plantilla " + c)));
    }
}

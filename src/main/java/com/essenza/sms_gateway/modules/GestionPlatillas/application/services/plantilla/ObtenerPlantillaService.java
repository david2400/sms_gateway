package com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ObtenerPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ObtenerPlantillaPorCodigoUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ObtenerPlantillaPorIdUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ObtenerPlantillaService implements ObtenerPlantillaUseCase {

    private final ObtenerPlantillaPorIdUseCase porId;
    private final ObtenerPlantillaPorCodigoUseCase porCodigo;

    @Override
    public PlantillaResponse obtener(Long id) {
        return porId.obtener(id);
    }

    @Override
    public PlantillaResponse obtenerPorCodigo(String codigo) {
        return porCodigo.obtenerPorCodigo(codigo);
    }
}

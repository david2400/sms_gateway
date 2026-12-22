package com.essenza.sms_gateway.modules.SmsCore.application.services.envio;

import com.essenza.sms_gateway.modules.SmsCore.application.input.envio.QuerySmsEnvioUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.routing.RefreshSmsRoutingUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.envio.FindSmsEnvioByIdUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.envio.SearchSmsEnviosUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.PageResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioDetalleResponse;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Consulta del log de envíos y administración de la caché de configuración (rutas, servicios por proveedor y plantillas).
 */
@Service
@RequiredArgsConstructor
public class SmsEnvioQueryService implements QuerySmsEnvioUseCase {

    private final FindSmsEnvioByIdUseCase findById;
    private final SearchSmsEnviosUseCase search;
    private final RefreshSmsRoutingUseCase refreshRouting;

    @Override
    public Optional<SmsEnvioDetalleResponse> findById(UUID envioId) {
        return findById.findById(envioId);
    }

    @Override
    public PageResult<SmsEnvioDetalleResponse> search(SmsEnvioFilter filter) {
        return search.search(filter);
    }

    public void refresh() {
        refreshRouting.refresh();
    }
}

package com.essenza.sms_gateway.modules.SmsCore.application.input.envio;

import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SmsEnvioDetalleResponse;
import java.util.Optional;
import java.util.UUID;

public interface FindSmsEnvioByIdUseCase {

    Optional<SmsEnvioDetalleResponse> findById(UUID envioId);
}

package com.essenza.sms_gateway.modules.SmsCore.application.services.envio;

import com.essenza.sms_gateway.modules.SmsCore.application.input.envio.FindSmsEnvioByIdUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioDetalleResponse;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.SmsEnvioQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FindSmsEnvioByIdService implements FindSmsEnvioByIdUseCase {

    private final SmsEnvioQueryPort queryPort;

    @Override
    public Optional<SmsEnvioDetalleResponse> findById(UUID envioId) {
        return queryPort.findById(envioId);
    }
}

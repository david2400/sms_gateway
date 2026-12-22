package com.essenza.sms_gateway.modules.INALAMBRIA.application.services.batch;

import com.essenza.sms_gateway.modules.INALAMBRIA.application.input.batch.InalambriaSendBatchUseCase;
import com.essenza.sms_gateway.modules.INALAMBRIA.domain.model.InalambriaProvider;
import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsBatchRequest;
import com.essenza.sms_gateway.shared.common.sms.spi.SmsBatchDispatchSpi;
import com.essenza.sms_gateway.shared.common.sms.dto.SmsBatchResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Delega en el motor masivo de SmsCore con la ruta (INALAMBRIA, tipo). El motor usa
 * {@code InalambriaMassiveSmsSender} (lotes de {@code sms.inalambria.massive.chunk-size}).
 */
@Service
@RequiredArgsConstructor
public class InalambriaSendBatchService implements InalambriaSendBatchUseCase {

    private final SmsBatchDispatchSpi sendSmsBatch;

    @Override
    public SmsBatchResponse send(SendSmsBatchRequest request) {
        return sendSmsBatch.send(request, InalambriaProvider.CODE);
    }
}

package com.essenza.sms_gateway.modules.SmsCore.application.services.envio;

import com.essenza.sms_gateway.modules.SmsCore.application.input.envio.SearchSmsEnviosUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.PageResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioDetalleResponse;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioFilter;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.SmsEnvioQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SearchSmsEnviosService implements SearchSmsEnviosUseCase {

    private static final int MAX_PAGE_SIZE = 200;

    private final SmsEnvioQueryPort queryPort;

    @Override
    public PageResult<SmsEnvioDetalleResponse> search(SmsEnvioFilter filter) {
        int size = Math.min(Math.max(1, filter.getSize()), MAX_PAGE_SIZE);
        int page = Math.max(0, filter.getPage());
        return queryPort.search(filter.toBuilder().page(page).size(size).build());
    }
}

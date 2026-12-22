package com.essenza.sms_gateway.modules.SmsCore.application.input.envio;

import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.PageResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioDetalleResponse;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioFilter;

public interface SearchSmsEnviosUseCase {

    PageResult<SmsEnvioDetalleResponse> search(SmsEnvioFilter filter);
}

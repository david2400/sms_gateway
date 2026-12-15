package com.essenza.sms_gateway.modules.SmsCore.application.input.envio;

import com.essenza.sms_gateway.modules.SmsCore.domain.dto.PageResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SmsEnvioDetalleResponse;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.SmsEnvioFilter;

public interface SearchSmsEnviosUseCase {

    PageResult<SmsEnvioDetalleResponse> search(SmsEnvioFilter filter);
}

package com.essenza.sms_gateway.modules.SmsCore.application.input.routing;

import com.essenza.sms_gateway.modules.SmsCore.domain.model.MessageType;
import java.util.Optional;

public interface GetPrimarySmsProviderUseCase {

    Optional<String> primaryProvider(MessageType type);
}

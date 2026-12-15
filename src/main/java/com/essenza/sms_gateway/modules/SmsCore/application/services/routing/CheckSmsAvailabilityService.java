package com.essenza.sms_gateway.modules.SmsCore.application.services.routing;

import com.essenza.sms_gateway.modules.SmsCore.application.input.routing.CheckSmsAvailabilityUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.MessageType;
import com.essenza.sms_gateway.modules.SmsCore.domain.ports.RoutingPolicyPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CheckSmsAvailabilityService implements CheckSmsAvailabilityUseCase {

    private final RoutingPolicyPort routingPolicy;

    @Override
    public boolean isAvailable(MessageType type) {
        return !routingPolicy.resolve(null, type).isEmpty();
    }
}

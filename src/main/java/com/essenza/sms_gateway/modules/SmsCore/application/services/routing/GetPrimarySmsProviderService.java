package com.essenza.sms_gateway.modules.SmsCore.application.services.routing;

import com.essenza.sms_gateway.modules.SmsCore.application.input.routing.GetPrimarySmsProviderUseCase;
import com.essenza.sms_gateway.shared.common.sms.model.MessageType;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.RoutePlan;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.RoutingPolicyPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class GetPrimarySmsProviderService implements GetPrimarySmsProviderUseCase {

    private final RoutingPolicyPort routingPolicy;

    @Override
    public Optional<String> primaryProvider(MessageType type) {
        RoutePlan plan = routingPolicy.resolve(null, type);
        return plan.isEmpty() ? Optional.empty() : Optional.of(plan.getSteps().get(0).getAccount().getProviderCode());
    }
}

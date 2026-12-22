package com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.SendGo4ClientsCampaignMessagesUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.SendGo4ClientsCampaignMessagesRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;
import com.essenza.sms_gateway.modules.Go4Clients.application.output.gateway.Go4ClientsCampaignPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SendGo4ClientsCampaignMessagesService implements SendGo4ClientsCampaignMessagesUseCase {

    private final Go4ClientsAccountResolver accounts;
    private final Go4ClientsCampaignPort campaignPort;

    @Override
    public Go4ClientsCampaignResult sendMessages(String campaignId, SendGo4ClientsCampaignMessagesRequest request) {
        return accounts.resolve(request.getCuenta())
                .map(account -> campaignPort.sendMessages(account, campaignId, request.getMessage(),
                        request.getDestinations(), request.getPriority(), request.getLandingCustomFields()))
                .orElseGet(() -> accounts.noAccount(request.getCuenta()));
    }
}

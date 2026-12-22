package com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.CreateGo4ClientsCampaignUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.CreateGo4ClientsCampaignRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;
import com.essenza.sms_gateway.modules.Go4Clients.application.output.gateway.Go4ClientsCampaignPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CreateGo4ClientsCampaignService implements CreateGo4ClientsCampaignUseCase {

    private final Go4ClientsAccountResolver accounts;
    private final Go4ClientsCampaignPort campaignPort;

    @Override
    public Go4ClientsCampaignResult create(CreateGo4ClientsCampaignRequest request) {
        return accounts.resolve(request.getCuenta())
                .map(account -> campaignPort.createCampaign(account, request.getName(), request.getSender()))
                .orElseGet(() -> accounts.noAccount(request.getCuenta()));
    }
}

package com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.CreateGo4ClientsCampaignRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;

public interface CreateGo4ClientsCampaignUseCase {

    Go4ClientsCampaignResult create(CreateGo4ClientsCampaignRequest request);
}

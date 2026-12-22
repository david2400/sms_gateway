package com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.SendGo4ClientsCampaignMessagesRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;

public interface SendGo4ClientsCampaignMessagesUseCase {

    Go4ClientsCampaignResult sendMessages(String campaignId, SendGo4ClientsCampaignMessagesRequest request);
}

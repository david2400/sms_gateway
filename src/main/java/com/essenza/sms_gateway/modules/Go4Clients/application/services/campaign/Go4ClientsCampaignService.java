package com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.Go4ClientsCampaignUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.CreateGo4ClientsCampaignUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.GetGo4ClientsCampaignReportUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.SendGo4ClientsCampaignMessagesUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.CreateGo4ClientsCampaignRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.SendGo4ClientsCampaignMessagesRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignReport;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Orquesta las campañas de Go4Clients tomando la cuenta desde BD ({@code sms_cuenta}).
 */
@Service
@RequiredArgsConstructor
public class Go4ClientsCampaignService implements Go4ClientsCampaignUseCase {

    private final CreateGo4ClientsCampaignUseCase createCampaign;
    private final SendGo4ClientsCampaignMessagesUseCase sendCampaignMessages;
    private final GetGo4ClientsCampaignReportUseCase getCampaignReport;

    @Override
    public Go4ClientsCampaignResult create(CreateGo4ClientsCampaignRequest request) {
        return createCampaign.create(request);
    }

    @Override
    public Go4ClientsCampaignResult sendMessages(String campaignId, SendGo4ClientsCampaignMessagesRequest request) {
        return sendCampaignMessages.sendMessages(campaignId, request);
    }

    @Override
    public Go4ClientsCampaignReport report(String campaignId, String cuenta) {
        return getCampaignReport.report(campaignId, cuenta);
    }
}

package com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignReport;

public interface GetGo4ClientsCampaignReportUseCase {

    Go4ClientsCampaignReport report(String campaignId, String cuenta);
}

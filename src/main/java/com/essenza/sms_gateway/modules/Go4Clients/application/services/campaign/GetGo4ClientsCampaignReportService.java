package com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.GetGo4ClientsCampaignReportUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignReport;
import com.essenza.sms_gateway.modules.Go4Clients.application.output.gateway.Go4ClientsCampaignPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetGo4ClientsCampaignReportService implements GetGo4ClientsCampaignReportUseCase {

    private final Go4ClientsAccountResolver accounts;
    private final Go4ClientsCampaignPort campaignPort;

    @Override
    public Go4ClientsCampaignReport report(String campaignId, String cuenta) {
        return accounts.resolve(cuenta)
                .map(account -> campaignPort.getReport(account, campaignId))
                .orElseGet(() -> Go4ClientsCampaignReport.builder().campaignId(campaignId)
                        .errorMessage(accounts.noAccount(cuenta).getErrorMessage()).build());
    }
}

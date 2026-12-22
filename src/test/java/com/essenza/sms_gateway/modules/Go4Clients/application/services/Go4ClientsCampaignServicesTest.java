package com.essenza.sms_gateway.modules.Go4Clients.application.services;

import com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign.CreateGo4ClientsCampaignService;
import com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign.GetGo4ClientsCampaignReportService;
import com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign.Go4ClientsAccountResolver;
import com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign.Go4ClientsCampaignService;
import com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign.SendGo4ClientsCampaignMessagesService;
import com.essenza.sms_gateway.modules.Go4Clients.application.services.sms.Go4ClientsSendSmsService;
import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.CreateGo4ClientsCampaignRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.SendGo4ClientsCampaignMessagesRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignReport;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;
import com.essenza.sms_gateway.modules.Go4Clients.application.output.gateway.Go4ClientsCampaignPort;
import com.essenza.sms_gateway.shared.common.sms.model.ProviderAccount;
import com.essenza.sms_gateway.shared.common.sms.spi.ProviderAccountQuerySpi;
import com.essenza.sms_gateway.shared.common.sms.spi.ProviderSmsDispatchSpi;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.CreateGo4ClientsCampaignUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.GetGo4ClientsCampaignReportUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.SendGo4ClientsCampaignMessagesUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.infrastructure.inbound.rest.Go4ClientsSmsController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class Go4ClientsCampaignServicesTest {

    private final ProviderAccountQuerySpi accounts = mock(ProviderAccountQuerySpi.class);
    private final Go4ClientsCampaignPort campaigns = mock(Go4ClientsCampaignPort.class);
    private final ProviderAccount account = ProviderAccount.builder().code("MAIN").providerCode("GO4CLIENTS").build();
    private CreateGo4ClientsCampaignService create;
    private SendGo4ClientsCampaignMessagesService send;
    private GetGo4ClientsCampaignReportService report;

    @BeforeEach
    void setUp() {
        Go4ClientsAccountResolver resolver = new Go4ClientsAccountResolver(accounts);
        create = new CreateGo4ClientsCampaignService(resolver, campaigns);
        send = new SendGo4ClientsCampaignMessagesService(resolver, campaigns);
        report = new GetGo4ClientsCampaignReportService(resolver, campaigns);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", " MAIN "})
    void delegatesEachOperationWithResolvedAccount(String cuenta) {
        if (cuenta == null || cuenta.isBlank()) {
            when(accounts.findFirstActive("GO4CLIENTS")).thenReturn(Optional.of(account));
        } else {
            when(accounts.findActive("GO4CLIENTS", "MAIN")).thenReturn(Optional.of(account));
        }
        var created = Go4ClientsCampaignResult.builder().success(true).campaignId("C1").build();
        var sent = Go4ClientsCampaignResult.builder().success(true).generatedMessages(1).build();
        var expectedReport = Go4ClientsCampaignReport.builder().success(true).campaignId("C1").total(1).build();
        var request = SendGo4ClientsCampaignMessagesRequest.builder()
                .cuenta(cuenta).message("Hello").destinations(List.of()).priority("HIGH")
                .landingCustomFields(Map.of("field", Map.of("key", "value"))).build();
        when(campaigns.createCampaign(account, "Campaign", "RANDOM")).thenReturn(created);
        when(campaigns.sendMessages(account, "C1", "Hello", request.getDestinations(), "HIGH",
                request.getLandingCustomFields())).thenReturn(sent);
        when(campaigns.getReport(account, "C1")).thenReturn(expectedReport);

        assertSame(created, create.create(CreateGo4ClientsCampaignRequest.builder()
                .cuenta(cuenta).name("Campaign").sender("RANDOM").build()));
        assertSame(sent, send.sendMessages("C1", request));
        assertSame(expectedReport, report.report("C1", cuenta));
        if (cuenta == null || cuenta.isBlank()) {
            verify(accounts, times(3)).findFirstActive("GO4CLIENTS");
        } else {
            verify(accounts, times(3)).findActive("GO4CLIENTS", "MAIN");
        }
        verifyNoMoreInteractions(accounts);
        verify(campaigns).createCampaign(account, "Campaign", "RANDOM");
        verify(campaigns).sendMessages(account, "C1", "Hello", request.getDestinations(), "HIGH",
                request.getLandingCustomFields());
        verify(campaigns).getReport(account, "C1");
        verifyNoMoreInteractions(campaigns);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", " MISSING "})
    void missingAccountNeverCallsProvider(String cuenta) {
        var created = create.create(CreateGo4ClientsCampaignRequest.builder().cuenta(cuenta).build());
        var sent = send.sendMessages("C1", SendGo4ClientsCampaignMessagesRequest.builder().cuenta(cuenta).build());
        var result = report.report("C1", cuenta);
        String message = cuenta == null || cuenta.isBlank()
                ? "No hay cuentas activas de Go4Clients en sms_cuenta"
                : "La cuenta " + cuenta + " no existe, está inactiva o no es de Go4Clients";

        assertFalse(created.isSuccess());
        assertEquals(Go4ClientsCampaignResult.ERROR_SIN_CUENTA, created.getErrorCode());
        assertEquals(cuenta, created.getCuenta());
        assertEquals(message, created.getErrorMessage());
        assertEquals(created, sent);
        assertFalse(result.isSuccess());
        assertEquals("C1", result.getCampaignId());
        assertEquals(message, result.getErrorMessage());
        verifyNoInteractions(campaigns);
    }

    @Test
    void springWiresSpecificUseCasesAndCompatibilityFacade() {
        new ApplicationContextRunner()
                .withBean(ProviderAccountQuerySpi.class, () -> accounts)
                .withBean(Go4ClientsCampaignPort.class, () -> campaigns)
                .withBean(ProviderSmsDispatchSpi.class, () -> mock(ProviderSmsDispatchSpi.class))
                .withUserConfiguration(Go4ClientsAccountResolver.class, CreateGo4ClientsCampaignService.class,
                        SendGo4ClientsCampaignMessagesService.class, GetGo4ClientsCampaignReportService.class,
                        Go4ClientsSendSmsService.class, Go4ClientsCampaignService.class, Go4ClientsSmsController.class)
                .run(context -> {
                    org.assertj.core.api.Assertions.assertThat(context).hasNotFailed()
                            .hasSingleBean(CreateGo4ClientsCampaignUseCase.class)
                            .hasSingleBean(SendGo4ClientsCampaignMessagesUseCase.class)
                            .hasSingleBean(GetGo4ClientsCampaignReportUseCase.class)
                            .hasSingleBean(Go4ClientsSmsController.class);
                    when(accounts.findFirstActive("GO4CLIENTS")).thenReturn(Optional.of(account));
                    var result = Go4ClientsCampaignResult.builder().success(true).campaignId("C1").build();
                    var expectedReport = Go4ClientsCampaignReport.builder().success(true).campaignId("C1").build();
                    when(campaigns.createCampaign(account, "Campaign", null)).thenReturn(result);
                    when(campaigns.sendMessages(account, "C1", "Hello", null, null, null)).thenReturn(result);
                    when(campaigns.getReport(account, "C1")).thenReturn(expectedReport);
                    var facade = context.getBean(Go4ClientsCampaignService.class);
                    assertSame(result, facade.create(CreateGo4ClientsCampaignRequest.builder().name("Campaign").build()));
                    assertSame(result, facade.sendMessages("C1",
                            SendGo4ClientsCampaignMessagesRequest.builder().message("Hello").build()));
                    assertSame(expectedReport, facade.report("C1", null));
                });
    }

    @ParameterizedTest
    @ValueSource(ints = {401, 429, 500})
    void preservesProviderFailures(int status) {
        when(accounts.findFirstActive("GO4CLIENTS")).thenReturn(Optional.of(account));
        var failure = Go4ClientsCampaignResult.failure("MAIN", status, "HTTP_ERROR", "Provider failure");
        var failedReport = Go4ClientsCampaignReport.builder().campaignId("C1").httpStatus(status)
                .errorMessage("Provider failure").build();
        var request = SendGo4ClientsCampaignMessagesRequest.builder().message("Hello").build();
        when(campaigns.createCampaign(account, "Campaign", null)).thenReturn(failure);
        when(campaigns.sendMessages(account, "C1", "Hello", null, null, null)).thenReturn(failure);
        when(campaigns.getReport(account, "C1")).thenReturn(failedReport);

        assertSame(failure, create.create(CreateGo4ClientsCampaignRequest.builder().name("Campaign").build()));
        assertSame(failure, send.sendMessages("C1", request));
        assertSame(failedReport, report.report("C1", null));
    }
}

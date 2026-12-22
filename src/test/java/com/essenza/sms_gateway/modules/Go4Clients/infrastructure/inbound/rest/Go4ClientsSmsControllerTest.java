package com.essenza.sms_gateway.modules.Go4Clients.infrastructure.inbound.rest;

import com.essenza.sms_gateway.modules.Go4Clients.application.input.sms.Go4ClientsSendSmsUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.CreateGo4ClientsCampaignUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.GetGo4ClientsCampaignReportUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.application.input.campaign.SendGo4ClientsCampaignMessagesUseCase;
import com.essenza.sms_gateway.modules.Go4Clients.domain.dto.campaign.CreateGo4ClientsCampaignRequest;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignReport;
import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class Go4ClientsSmsControllerTest {

    private final Go4ClientsSendSmsUseCase sms = mock(Go4ClientsSendSmsUseCase.class);
    private final CreateGo4ClientsCampaignUseCase create = mock(CreateGo4ClientsCampaignUseCase.class);
    private final SendGo4ClientsCampaignMessagesUseCase send = mock(SendGo4ClientsCampaignMessagesUseCase.class);
    private final GetGo4ClientsCampaignReportUseCase report = mock(GetGo4ClientsCampaignReportUseCase.class);
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.standaloneSetup(new Go4ClientsSmsController(sms, create, send, report)).build();
    }

    @Test
    void createsCampaignThroughSpecificUseCase() throws Exception {
        when(create.create(any())).thenReturn(Go4ClientsCampaignResult.builder().success(true).campaignId("C1").build());

        mvc.perform(post("/v1/sms/go4clients/campaigns").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Campaign\",\"sender\":\"RANDOM\",\"cuenta\":\"MAIN\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.campaignId").value("C1"));
        verify(create).create(CreateGo4ClientsCampaignRequest.builder()
                .name("Campaign").sender("RANDOM").cuenta("MAIN").build());
        verifyNoInteractions(sms, send, report);
    }

    @Test
    void sendsCampaignMessagesThroughSpecificUseCase() throws Exception {
        when(send.sendMessages(eq("C1"), any())).thenReturn(Go4ClientsCampaignResult.builder()
                .success(true).generatedMessages(1).build());

        mvc.perform(post("/v1/sms/go4clients/campaigns/C1/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Hello\",\"destinations\":[{\"phoneNumber\":\"3157132338\"}]}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.generatedMessages").value(1));
        verify(send).sendMessages(eq("C1"), argThat(request -> "Hello".equals(request.getMessage())
                && request.getDestinations().size() == 1));
        verifyNoInteractions(sms, create, report);
    }

    @ParameterizedTest
    @CsvSource({"CUENTA_NO_CONFIGURADA,422", "HTTP_ERROR,502"})
    void preservesCampaignErrorStatuses(String errorCode, int status) throws Exception {
        var failure = Go4ClientsCampaignResult.failure("MAIN", null, errorCode, "Failure");
        when(create.create(any())).thenReturn(failure);
        when(send.sendMessages(eq("C1"), any())).thenReturn(failure);

        mvc.perform(post("/v1/sms/go4clients/campaigns").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Campaign\"}"))
                .andExpect(status().is(status));
        mvc.perform(post("/v1/sms/go4clients/campaigns/C1/messages").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\":\"Hello\",\"destinations\":[{\"phoneNumber\":\"3157132338\"}]}"))
                .andExpect(status().is(status));
    }

    @ParameterizedTest
    @CsvSource({"true,200", "false,502"})
    void preservesReportStatusAndAccountParameter(boolean success, int status) throws Exception {
        when(report.report("C1", "MAIN")).thenReturn(Go4ClientsCampaignReport.builder()
                .success(success).campaignId("C1").build());

        mvc.perform(get("/v1/sms/go4clients/campaigns/C1/report").param("cuenta", "MAIN"))
                .andExpect(status().is(status)).andExpect(jsonPath("$.campaignId").value("C1"));
        verify(report).report("C1", "MAIN");
        verifyNoInteractions(sms, create, send);
    }

    @Test
    void reportAllowsOmittedAccount() throws Exception {
        when(report.report("C1", null)).thenReturn(Go4ClientsCampaignReport.builder().success(true).build());

        mvc.perform(get("/v1/sms/go4clients/campaigns/C1/report")).andExpect(status().isOk());
        verify(report).report("C1", null);
    }

    @Test
    void rejectsInvalidRequestsBeforeCallingUseCases() throws Exception {
        mvc.perform(post("/v1/sms/go4clients/campaigns").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/v1/sms/go4clients/campaigns/C1/messages")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"Hello\",\"destinations\":[]}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(sms, create, send, report);
    }
}

package com.essenza.sms_gateway.modules.SmsCore.application.services;

import com.essenza.sms_gateway.modules.SmsCore.application.services.envio.FindSmsEnvioByIdService;
import com.essenza.sms_gateway.modules.SmsCore.application.services.envio.SearchSmsEnviosService;
import com.essenza.sms_gateway.modules.SmsCore.application.services.envio.SmsEnvioQueryService;
import com.essenza.sms_gateway.modules.SmsCore.application.services.otp.*;
import com.essenza.sms_gateway.modules.SmsCore.application.services.routing.*;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.PageResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioDetalleResponse;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.envio.SmsEnvioFilter;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.OtpSendResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.dto.otp.SendOtpRequest;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.*;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.ProviderServiceCatalogPort;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.RoutingPolicyPort;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.SmsEnvioQueryPort;
import com.essenza.sms_gateway.shared.common.sms.model.MessageType;
import com.essenza.sms_gateway.shared.common.sms.model.ProviderAccount;
import com.essenza.sms_gateway.shared.common.sms.spi.SmsTemplatePort;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.OtpService;
import com.essenza.sms_gateway.modules.SmsCore.infrastructure.inbound.rest.OtpController;
import com.essenza.sms_gateway.modules.SmsCore.infrastructure.inbound.rest.SmsEnvioController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SmsQueryAndOtpServicesTest {

    private final OtpService otp = mock(OtpService.class);
    private final RoutingPolicyPort routing = mock(RoutingPolicyPort.class);
    private final SmsEnvioQueryPort query = mock(SmsEnvioQueryPort.class);
    private final ProviderServiceCatalogPort catalog = mock(ProviderServiceCatalogPort.class);
    private final SendCustomOtpService custom = new SendCustomOtpService(otp);
    private final SendAutoOtpService auto = new SendAutoOtpService(otp);
    private final SendDefaultOtpService defaults = new SendDefaultOtpService(otp);
    private final CheckSmsAvailabilityService availability = new CheckSmsAvailabilityService(routing);
    private final GetPrimarySmsProviderService primary = new GetPrimarySmsProviderService(routing);
    private final FindSmsEnvioByIdService byId = new FindSmsEnvioByIdService(query);
    private final SearchSmsEnviosService search = new SearchSmsEnviosService(query);

    @Test
    void otpOperationsPreserveArgumentsAndDefaultMessage() {
        var result = OtpSendResult.builder().success(true).build();
        var request = SendOtpRequest.builder().phoneNumber("3001234567").build();
        when(otp.send(request, "KEY")).thenReturn(result);
        when(otp.sendAutoGenerate("3001234567", "Custom {OTP}", 7, "ACCOUNT")).thenReturn(result);
        when(otp.sendAutoGenerate("3001234567", "Tu código de verificación es: {OTP}. Válido por 5 minutos.", 5, "ACCOUNT"))
                .thenReturn(result);
        assertSame(result, custom.send(request, "KEY"));
        assertSame(result, auto.sendAutoGenerate("3001234567", "Custom {OTP}", 7, "ACCOUNT"));
        assertSame(result, defaults.sendWithDefaultMessage("3001234567", "ACCOUNT"));
        verify(otp).send(request, "KEY");
        verify(otp).sendAutoGenerate("3001234567", "Custom {OTP}", 7, "ACCOUNT");
        verify(otp).sendAutoGenerate("3001234567", "Tu código de verificación es: {OTP}. Válido por 5 minutos.", 5, "ACCOUNT");
        verifyNoMoreInteractions(otp);
    }

    @Test
    void availabilityAndPrimaryProviderHandleEmptyAndConfiguredRoutes() {
        when(routing.resolve(null, MessageType.OTP)).thenReturn(RoutePlan.empty(null, MessageType.OTP));
        assertFalse(availability.isAvailable(MessageType.OTP));
        assertTrue(primary.primaryProvider(MessageType.OTP).isEmpty());
        when(routing.resolve(null, MessageType.OTP)).thenReturn(RoutePlan.builder().step(RouteStep.builder()
                .account(ProviderAccount.builder().providerCode("MOCK").build()).build()).build());
        assertTrue(availability.isAvailable(MessageType.OTP));
        assertEquals(Optional.of("MOCK"), primary.primaryProvider(MessageType.OTP));
    }

    @ParameterizedTest
    @CsvSource({"-1,0,0,1", "2,500,2,200", "1,20,1,20"})
    void searchKeepsPaginationBoundsAndFilters(int page, int size, int expectedPage, int expectedSize) {
        var filter = SmsEnvioFilter.builder().page(page).size(size).destino("3001234567")
                .tipoMensaje(MessageType.OTP).proveedor("MOCK").build();
        var response = PageResult.<SmsEnvioDetalleResponse>builder().content(List.of()).build();
        when(query.search(any())).thenReturn(response);
        assertSame(response, search.search(filter));
        verify(query).search(filter.toBuilder().page(expectedPage).size(expectedSize).build());
    }

    @Test
    void findByIdKeepsOptionalSemantics() {
        UUID id = UUID.randomUUID();
        when(query.findById(id)).thenReturn(Optional.empty());
        assertTrue(byId.findById(id).isEmpty());
        verify(query).findById(id);
    }

    @Test
    void refreshInvalidatesAllCachesInOriginalOrderAndWorksWithoutTemplates() {
        var templates = mock(SmsTemplatePort.class);
        new RefreshSmsRoutingService(routing, catalog, Optional.of(templates)).refresh();
        var order = inOrder(routing, catalog, templates);
        order.verify(routing).refresh();
        order.verify(catalog).refresh();
        order.verify(templates).refresh();
        order.verifyNoMoreInteractions();
        new RefreshSmsRoutingService(routing, catalog, Optional.empty()).refresh();
        verify(routing, times(2)).refresh();
        verify(catalog, times(2)).refresh();
    }

    @Test
    void compatibilityFacadesDelegateToSpecificUseCases() {
        var result = OtpSendResult.builder().success(true).build();
        when(otp.send(any(), any())).thenReturn(result);
        var facade = new OtpSendService(custom, auto, defaults, availability, primary);
        assertSame(result, facade.send(SendOtpRequest.builder().build(), "KEY"));
        facade.sendAutoGenerate("phone", "message", 7, "ACCOUNT");
        facade.sendWithDefaultMessage("phone", "ACCOUNT");
        verify(otp).sendAutoGenerate("phone", "message", 7, "ACCOUNT");
        verify(otp).sendAutoGenerate("phone", "Tu código de verificación es: {OTP}. Válido por 5 minutos.", 5, "ACCOUNT");
        when(routing.resolve(null, MessageType.OTP)).thenReturn(RoutePlan.empty(null, MessageType.OTP));
        assertFalse(facade.isAvailable(MessageType.OTP));
        assertTrue(facade.primaryProvider(MessageType.OTP).isEmpty());
        var queryFacade = new SmsEnvioQueryService(byId, search, new RefreshSmsRoutingService(routing, catalog, Optional.empty()));
        UUID id = UUID.randomUUID();
        assertTrue(queryFacade.findById(id).isEmpty());
        queryFacade.search(SmsEnvioFilter.builder().build());
        queryFacade.refresh();
        verify(query).search(SmsEnvioFilter.builder().build());
        verify(routing).refresh();
    }

    @Test
    void otpControllerKeepsAutoAndSimpleRoutesAndDefaults() throws Exception {
        when(otp.sendAutoGenerate(anyString(), anyString(), anyInt(), any())).thenReturn(OtpSendResult.builder().success(true).build());
        var mvc = MockMvcBuilders.standaloneSetup(new OtpController(custom, auto, defaults, availability, primary)).build();
        mvc.perform(post("/otp/send-auto").param("phoneNumber", "3001234567").param("cuenta", "ACCOUNT"))
                .andExpect(status().isOk());
        verify(otp).sendAutoGenerate("3001234567", "Your verification code is: {OTP}. Valid for 5 minutes.", 5, "ACCOUNT");
        mvc.perform(post("/otp/send-simple").param("phoneNumber", "3001234567")).andExpect(status().isOk());
        verify(otp).sendAutoGenerate("3001234567", "Tu código de verificación es: {OTP}. Válido por 5 minutos.", 5, null);
    }

    @Test
    void otpControllerPreservesPinPartialSuccessAndIdempotency() throws Exception {
        when(otp.send(any(), eq("KEY"))).thenReturn(OtpSendResult.builder().success(false).otpSent(true).build());
        var mvc = MockMvcBuilders.standaloneSetup(new OtpController(custom, auto, defaults, availability, primary)).build();
        mvc.perform(post("/otp/send-with-pin").header("Idempotency-Key", "KEY").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\":\"3001234567\"}"))
                .andExpect(status().isOk());
        verify(otp).send(argThat(SendOtpRequest::isWithPinUpdate), eq("KEY"));
        mvc.perform(post("/otp/send").header("Idempotency-Key", "KEY").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"phoneNumber\":\"3001234567\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void otpStatusKeepsUnavailableFallback() throws Exception {
        when(routing.resolve(null, MessageType.OTP)).thenReturn(RoutePlan.empty(null, MessageType.OTP));
        var mvc = MockMvcBuilders.standaloneSetup(new OtpController(custom, auto, defaults, availability, primary)).build();
        mvc.perform(get("/otp/status")).andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false)).andExpect(jsonPath("$.provider").value("Sin ruta OTP"));
    }

    @Test
    void logControllerKeepsNotFoundPaginationAndRefresh() throws Exception {
        when(query.search(any())).thenReturn(PageResult.<SmsEnvioDetalleResponse>builder().content(List.of()).build());
        var refresh = new RefreshSmsRoutingService(routing, catalog, Optional.empty());
        var mvc = MockMvcBuilders.standaloneSetup(new SmsEnvioController(byId, search, refresh)).build();
        mvc.perform(get("/v1/sms/envios/" + UUID.randomUUID())).andExpect(status().isNotFound());
        mvc.perform(get("/v1/sms/envios").param("page", "-1").param("size", "500"))
                .andExpect(status().isOk());
        verify(query).search(argThat(filter -> filter.getPage() == 0 && filter.getSize() == 200));
        mvc.perform(post("/v1/sms/admin/routing-cache/refresh")).andExpect(status().isNoContent());
        verify(routing).refresh();
        verify(catalog).refresh();
    }
}

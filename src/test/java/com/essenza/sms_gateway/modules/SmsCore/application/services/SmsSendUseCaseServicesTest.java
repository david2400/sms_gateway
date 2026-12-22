package com.essenza.sms_gateway.modules.SmsCore.application.services;

import com.essenza.sms_gateway.modules.SmsCore.application.services.sms.SmsSendService;
import com.essenza.sms_gateway.modules.SmsCore.application.input.content.ResolveSmsContentUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.services.sms.SendSmsBatchService;
import com.essenza.sms_gateway.modules.SmsCore.application.services.sms.SendSmsByProviderService;
import com.essenza.sms_gateway.modules.SmsCore.application.services.sms.SmsDispatchFactory;
import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsBatchRequest;
import com.essenza.sms_gateway.shared.common.sms.dto.SendSmsRequest;
import com.essenza.sms_gateway.shared.common.sms.exception.SmsContenidoException;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.*;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchStatus;
import com.essenza.sms_gateway.shared.common.sms.model.MessageType;
import com.essenza.sms_gateway.shared.common.sms.model.ResolvedContent;
import com.essenza.sms_gateway.shared.common.sms.model.SmsDispatch;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.DispatchPlanner;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsBatchDispatchService;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsDispatchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SmsSendUseCaseServicesTest {

    private final SmsDispatchService dispatch = mock(SmsDispatchService.class);
    private final SmsBatchDispatchService batchDispatch = mock(SmsBatchDispatchService.class);
    private final ResolveSmsContentUseCase content = mock(ResolveSmsContentUseCase.class);
    private final DispatchPlanner planner = mock(DispatchPlanner.class);
    private final SmsDispatchFactory factory = new SmsDispatchFactory(content, planner);
    private final SmsSendService central = new SmsSendService(dispatch, factory);
    private final SendSmsByProviderService provider = new SendSmsByProviderService(dispatch, factory);
    private final SendSmsBatchService batch = new SendSmsBatchService(batchDispatch, content);

    @Test
    void centralPreservesRoutingAccountAndIdempotency() {
        var request = SendSmsRequest.builder().to("3001234567").message("Hello").tipoMensaje(MessageType.OTP)
                .cuenta("ACCOUNT").proveedor("PREFERRED").sender("SENDER").ruta(" ROUTE ").build();
        when(content.resolve("Hello", null, null, MessageType.OTP))
                .thenReturn(new ResolvedContent(MessageType.OTP, null, List.of("Hello")));
        var result = DispatchResult.builder().status(DispatchStatus.ENVIADO).build();
        when(dispatch.dispatch(any(), eq(DispatchChannel.CENTRAL), isNull())).thenReturn(result);

        assertSame(result, central.send(request, " KEY "));
        var captor = ArgumentCaptor.forClass(SmsDispatch.class);
        verify(dispatch).dispatch(captor.capture(), eq(DispatchChannel.CENTRAL), isNull());
        SmsDispatch message = captor.getValue();
        assertEquals("KEY", message.getIdempotencyKey());
        assertEquals("ROUTE", message.getRouteReference());
        assertEquals("PREFERRED", message.getPreferredProvider());
        assertEquals("ACCOUNT", message.getAccountCode());
        assertEquals("57", message.getCountryCode());
        assertEquals("SENDER", message.getSender());
        verifyNoInteractions(planner, batchDispatch);
    }

    @Test
    void providerDiscardsPreferredProviderButPreservesExplicitCountryAndTemplate() {
        var request = SendSmsRequest.builder().to("3001234567").plantilla("TEMPLATE").countryCode("1")
                .proveedor("IGNORED").build();
        when(content.resolve(null, "TEMPLATE", null, null))
                .thenReturn(new ResolvedContent(MessageType.NORMAL, "TEMPLATE", List.of("Rendered")));
        provider.send("MOCK", request, "  ");
        var captor = ArgumentCaptor.forClass(SmsDispatch.class);
        verify(dispatch).dispatch(captor.capture(), eq(DispatchChannel.PROVEEDOR), eq("MOCK"));
        assertNull(captor.getValue().getPreferredProvider());
        assertNull(captor.getValue().getIdempotencyKey());
        assertEquals("1", captor.getValue().getCountryCode());
        assertEquals("TEMPLATE", captor.getValue().getTemplateCode());
        assertEquals("Rendered", captor.getValue().getText());
    }

    @Test
    void providerAcceptsPrebuiltMessageUnchanged() {
        var message = SmsDispatch.builder().to("3001234567").text("Hello").type(MessageType.NORMAL).build();
        provider.send("INALAMBRIA", message);
        verify(dispatch).dispatch(same(message), eq(DispatchChannel.PROVEEDOR), eq("INALAMBRIA"));
        verifyNoInteractions(content, planner);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void missingProviderRejectedBeforeResolvingOrDispatching(String code) {
        assertThrows(IllegalArgumentException.class, () -> provider.send(code, SendSmsRequest.builder().build(), null));
        assertThrows(IllegalArgumentException.class, () -> provider.send(code, SmsDispatch.builder().build()));
        verifyNoInteractions(dispatch, content);
    }

    @Test
    void routeSuppliesContentTypeWhenRequestOmitsIt() {
        when(planner.routeType("ROUTE")).thenReturn(Optional.of(MessageType.OTP));
        when(content.resolve("Hello", null, null, MessageType.OTP))
                .thenReturn(new ResolvedContent(MessageType.OTP, null, List.of("Hello")));
        factory.create(SendSmsRequest.builder().ruta(" ROUTE ").message("Hello").build(), null, true);
        verify(content).resolve("Hello", null, null, MessageType.OTP);
    }

    @Test
    void missingRouteKeepsNormalFallbackForTextAndTemplateDefaultForTemplate() {
        when(planner.routeType("MISSING")).thenReturn(Optional.empty());
        when(content.resolve("Hello", null, null, MessageType.NORMAL))
                .thenReturn(new ResolvedContent(MessageType.NORMAL, null, List.of("Hello")));
        when(content.resolve(null, "TEMPLATE", null, null))
                .thenReturn(new ResolvedContent(MessageType.OTP, "TEMPLATE", List.of("Rendered")));
        assertEquals(MessageType.NORMAL, factory.create(SendSmsRequest.builder()
                .ruta("MISSING").message("Hello").build(), null, true).getType());
        assertEquals(MessageType.OTP, factory.create(SendSmsRequest.builder()
                .ruta("MISSING").plantilla("TEMPLATE").build(), null, true).getType());
    }

    @Test
    void whatsappContentNeverReachesSmsDispatch() {
        when(content.resolve(any(), any(), any(), any()))
                .thenReturn(new ResolvedContent(MessageType.WHATSAPP, null, List.of("Hello")));
        assertThrows(SmsContenidoException.class, () -> central.send(SendSmsRequest.builder().build(), null));
        assertThrows(SmsContenidoException.class, () -> provider.send("MOCK", SendSmsRequest.builder().build(), null));
        verifyNoInteractions(dispatch);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "INALAMBRIA"})
    void batchPreservesChannelPersonalizationAndCounts(String providerCode) {
        var request = SendSmsBatchRequest.builder().plantilla("TEMPLATE").variables(Map.of("global", "value"))
                .cuenta("ACCOUNT").proveedor("PREFERRED").sender("SENDER").destinations(List.of(
                        SendSmsBatchRequest.Destinatario.builder().to("3001234567").variables(Map.of("name", "Ana")).build(),
                        SendSmsBatchRequest.Destinatario.builder().to("3001234568").countryCode("1").build())).build();
        when(content.resolveBatch(eq(null), eq("TEMPLATE"), eq(request.getVariables()), anyList(), eq(null)))
                .thenReturn(new ResolvedContent(MessageType.MASIVO, "TEMPLATE", List.of("Hello Ana", "Hello Luis")));
        boolean isCentral = providerCode == null || providerCode.isBlank();
        when(batchDispatch.dispatch(anyList(), eq(MessageType.MASIVO), any(), any(), any(), eq("ACCOUNT"), anyString()))
                .thenReturn(List.of(DispatchResult.builder().status(DispatchStatus.ENVIADO).build(),
                        DispatchResult.builder().status(DispatchStatus.FALLIDO).build()));
        var response = batch.send(request, providerCode);
        assertEquals(2, response.getTotal());
        assertEquals(1, response.getEnviados());
        assertEquals(1, response.getFallidos());
        assertEquals("TEMPLATE", response.getPlantilla());
        verify(batchDispatch).dispatch(argThat(messages -> messages.size() == 2
                        && "Hello Ana".equals(messages.get(0).getText())
                        && "57".equals(messages.get(0).getCountryCode())
                        && "1".equals(messages.get(1).getCountryCode())
                        && "SENDER".equals(messages.get(0).getSender())
                        && "ACCOUNT".equals(messages.get(1).getAccountCode())),
                eq(MessageType.MASIVO), eq(isCentral ? DispatchChannel.CENTRAL : DispatchChannel.PROVEEDOR),
                eq(isCentral ? null : providerCode), eq(isCentral ? "PREFERRED" : null), eq("ACCOUNT"), eq(response.getLoteId()));
    }

    @Test
    void invalidBatchContentPreventsAllDispatch() {
        var request = SendSmsBatchRequest.builder().destinations(List.of(
                SendSmsBatchRequest.Destinatario.builder().to("3001234567").build())).build();
        when(content.resolveBatch(any(), any(), any(), any(), any()))
                .thenThrow(SmsContenidoException.validacion("Invalid variables"));
        assertThrows(SmsContenidoException.class, () -> batch.send(request));
        verifyNoInteractions(batchDispatch);
    }
}

package com.essenza.sms_gateway.architecture;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ObtenerPlantillaPorCodigoUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.Plantilla;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.repository.PlantillaAdminPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.cache.PlantillaCachePort;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.repository.PlantillaQueryPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.services.PlantillaValidator;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.services.TemplateRenderer;
import com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.inbound.rest.PlantillaAdminController;
import com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.outbound.mappers.PlantillaApiMapper;
import com.essenza.sms_gateway.modules.INALAMBRIA.application.services.batch.InalambriaSendBatchService;
import com.essenza.sms_gateway.modules.INALAMBRIA.application.services.sms.InalambriaSendSmsService;
import com.essenza.sms_gateway.modules.INALAMBRIA.application.services.whatsapp.InalambriaSendWhatsAppService;
import com.essenza.sms_gateway.modules.Mock.application.services.sms.MockSendSmsService;
import com.essenza.sms_gateway.modules.INALAMBRIA.infrastructure.inbound.rest.InalambriaSmsController;
import com.essenza.sms_gateway.modules.INALAMBRIA.infrastructure.inbound.rest.InalambriaWhatsAppController;
import com.essenza.sms_gateway.modules.Mock.infrastructure.inbound.rest.MockSmsController;
import com.essenza.sms_gateway.modules.SmsCore.application.input.sms.SendSmsBatchUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.sms.SendSmsByProviderUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.input.sms.SendSmsUseCase;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.DispatchChannel;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchResult;
import com.essenza.sms_gateway.shared.common.sms.model.DispatchStatus;
import com.essenza.sms_gateway.shared.common.sms.model.MessageType;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.ProviderAccountQueryPort;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.ProviderServiceCatalogPort;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.RoutingPolicyPort;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.SmsEnvioQueryPort;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.DispatchPlanner;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.OtpService;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsBatchDispatchService;
import com.essenza.sms_gateway.modules.SmsCore.domain.services.SmsDispatchService;
import com.essenza.sms_gateway.modules.SmsCore.infrastructure.inbound.rest.SmsCentralController;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mapstruct.factory.Mappers;
import org.springframework.aop.support.AopUtils;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.SimpleTransactionStatus;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ApplicationUseCaseWiringTest {

    private final SmsDispatchService dispatch = mock(SmsDispatchService.class);
    private final SmsBatchDispatchService batch = mock(SmsBatchDispatchService.class);
    private final PlantillaAdminPort admin = mock(PlantillaAdminPort.class);
    private final PlatformTransactionManager transactions = mock(PlatformTransactionManager.class);
    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withUserConfiguration(ApplicationLayer.class)
            .withBean(SmsDispatchService.class, () -> dispatch)
            .withBean(SmsBatchDispatchService.class, () -> batch)
            .withBean(DispatchPlanner.class, () -> mock(DispatchPlanner.class))
            .withBean(OtpService.class, () -> mock(OtpService.class))
            .withBean(SmsEnvioQueryPort.class, () -> mock(SmsEnvioQueryPort.class))
            .withBean(RoutingPolicyPort.class, () -> mock(RoutingPolicyPort.class))
            .withBean(ProviderServiceCatalogPort.class, () -> mock(ProviderServiceCatalogPort.class))
            .withBean(ProviderAccountQueryPort.class, () -> mock(ProviderAccountQueryPort.class))
            .withBean(PlantillaAdminPort.class, () -> admin)
            .withBean(PlantillaQueryPort.class, () -> mock(PlantillaQueryPort.class))
            .withBean(PlantillaCachePort.class, () -> mock(PlantillaCachePort.class))
            .withBean(PlantillaValidator.class, () -> mock(PlantillaValidator.class))
            .withBean(TemplateRenderer.class, TemplateRenderer::new)
            .withBean(PlantillaApiMapper.class, () -> Mappers.getMapper(PlantillaApiMapper.class))
            .withBean(PlatformTransactionManager.class, () -> transactions);

    @Test
    void allFourModulesWireWithoutAmbiguousUseCasesAndKeepReadOnlyTransactions() {
        when(transactions.getTransaction(any())).thenAnswer(invocation -> new SimpleTransactionStatus());
        var plantilla = new Plantilla();
        plantilla.setCodigo("SALUDO");
        when(admin.findByCodigo("SALUDO")).thenReturn(Optional.of(plantilla));
        runner.run(context -> {
            assertThat(context).hasNotFailed().hasSingleBean(SendSmsUseCase.class)
                    .hasSingleBean(SendSmsByProviderUseCase.class).hasSingleBean(SendSmsBatchUseCase.class)
                    .hasSingleBean(InalambriaSmsController.class).hasSingleBean(InalambriaWhatsAppController.class)
                    .hasSingleBean(MockSmsController.class).hasSingleBean(PlantillaAdminController.class)
                    .hasSingleBean(InalambriaSendSmsService.class).hasSingleBean(InalambriaSendBatchService.class)
                    .hasSingleBean(InalambriaSendWhatsAppService.class).hasSingleBean(MockSendSmsService.class);
            var service = context.getBean(ObtenerPlantillaPorCodigoUseCase.class);
            assertThat(AopUtils.isAopProxy(service)).isTrue();
            assertThat(service.obtenerPorCodigo(" saludo ").getCodigo()).isEqualTo("SALUDO");
            verify(transactions).getTransaction(argThat(definition -> definition.isReadOnly()));
            verify(transactions).commit(any());
        });
    }

    @ParameterizedTest
    @CsvSource({"mock,MOCK", "inalambria,INALAMBRIA", "central,CENTRAL"})
    void realControllersAndServicesKeepProviderChannelAndIdempotency(String endpoint, String provider) {
        var result = DispatchResult.builder().status(DispatchStatus.ENVIADO).build();
        when(dispatch.dispatch(any(), any(), any())).thenReturn(result);
        runner.run(context -> {
            assertThat(context).hasNotFailed();
            Object controller = switch (endpoint) {
                case "mock" -> context.getBean(MockSmsController.class);
                case "inalambria" -> context.getBean(InalambriaSmsController.class);
                default -> context.getBean(SmsCentralController.class);
            };
            String path = endpoint.equals("central") ? "/v1/sms/send" : "/v1/sms/" + endpoint + "/send";
            var mvc = MockMvcBuilders.standaloneSetup(controller).setMessageConverters(converter()).build();
            mvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).header("Idempotency-Key", " KEY ")
                            .content("{\"to\":\"3001234567\",\"message\":\"Hello\",\"tipo_mensaje\":\"NORMAL\",\"cuenta\":\"ACCOUNT\"}"))
                    .andExpect(status().isOk());
            verify(dispatch).dispatch(argThat(message -> "KEY".equals(message.getIdempotencyKey())
                            && "ACCOUNT".equals(message.getAccountCode()) && "Hello".equals(message.getText())),
                    eq(endpoint.equals("central") ? DispatchChannel.CENTRAL : DispatchChannel.PROVEEDOR),
                    eq(endpoint.equals("central") ? null : provider));
        });
    }

    @Test
    void inalambriaNativeSmsOptionsStillReachEngine() {
        when(dispatch.dispatch(any(), any(), any())).thenReturn(DispatchResult.builder().status(DispatchStatus.ENVIADO).build());
        runner.run(context -> {
            var mvc = MockMvcBuilders.standaloneSetup(context.getBean(InalambriaSmsController.class))
                    .setMessageConverters(converter()).build();
            mvc.perform(post("/v1/sms/inalambria/send").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"to\":\"3001234567\",\"message\":\"Hello\",\"tipo_mensaje\":\"BIDIRECCIONAL\","
                                    + "\"short_code\":\" 12345 \",\"template_id\":4,\"message_pattern\":\"1\",\"flash_sms\":true}"))
                    .andExpect(status().isOk());
            verify(dispatch).dispatch(argThat(message -> "12345".equals(message.getSender())
                            && message.getProviderOptions().containsValue("4")
                            && message.getProviderOptions().containsValue("true")),
                    eq(DispatchChannel.PROVEEDOR), eq("INALAMBRIA"));
        });
    }

    @Test
    void inalambriaWhatsAppKeepsDedicatedChannelAndTemplate() {
        when(dispatch.dispatch(any(), any(), any())).thenReturn(DispatchResult.builder().status(DispatchStatus.ENVIADO).build());
        runner.run(context -> {
            var mvc = MockMvcBuilders.standaloneSetup(context.getBean(InalambriaWhatsAppController.class))
                    .setMessageConverters(converter()).build();
            mvc.perform(post("/v1/whatsapp/inalambria/send").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"to\":\"3001234567\",\"template_id\":\"TEMPLATE\",\"parameters\":[\"Ana\"]}"))
                    .andExpect(status().isOk());
            verify(dispatch).dispatch(argThat(message -> message.getType() == MessageType.WHATSAPP
                            && "TEMPLATE".equals(message.getExternalTemplateId())
                            && message.getTemplateParameters().equals(List.of("Ana"))),
                    eq(DispatchChannel.PROVEEDOR), eq("INALAMBRIA"));
        });
    }

    @Test
    void inalambriaBatchStillUsesProviderSpecificEngine() {
        when(batch.dispatch(anyList(), any(), any(), any(), any(), any(), anyString()))
                .thenReturn(List.of(DispatchResult.builder().status(DispatchStatus.ENVIADO).build()));
        runner.run(context -> {
            var mvc = MockMvcBuilders.standaloneSetup(context.getBean(InalambriaSmsController.class))
                    .setMessageConverters(converter()).build();
            mvc.perform(post("/v1/sms/inalambria/batch").contentType(MediaType.APPLICATION_JSON)
                            .content("{\"message\":\"Hello\",\"tipo_mensaje\":\"MASIVO\",\"destinations\":[{\"to\":\"3001234567\"}]}"))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.enviados").value(1));
            verify(batch).dispatch(anyList(), eq(MessageType.MASIVO), eq(DispatchChannel.PROVEEDOR),
                    eq("INALAMBRIA"), isNull(), isNull(), anyString());
        });
    }

    @ParameterizedTest
    @CsvSource({"VALIDACION,400", "RUTA_NO_CONFIGURADA,422", "TODAS_LAS_CUENTAS_FALLARON,502"})
    void mockAndInalambriaKeepErrorStatusMapping(String code, int status) {
        when(dispatch.dispatch(any(), any(), any())).thenReturn(DispatchResult.builder().status(DispatchStatus.FALLIDO)
                .errorCode(code).build());
        runner.run(context -> {
            for (Object controller : List.of(context.getBean(MockSmsController.class), context.getBean(InalambriaSmsController.class))) {
                String provider = controller instanceof MockSmsController ? "mock" : "inalambria";
                var mvc = MockMvcBuilders.standaloneSetup(controller).setMessageConverters(converter()).build();
                mvc.perform(post("/v1/sms/" + provider + "/send").contentType(MediaType.APPLICATION_JSON)
                                .content("{\"to\":\"3001234567\",\"message\":\"Hello\",\"tipo_mensaje\":\"NORMAL\"}"))
                        .andExpect(status().is(status));
            }
        });
    }

    private static MappingJackson2HttpMessageConverter converter() {
        return new MappingJackson2HttpMessageConverter(Jackson2ObjectMapperBuilder.json()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build());
    }

    @Configuration(proxyBeanMethods = false)
    @EnableTransactionManagement
    @ComponentScan(basePackages = {
            "com.essenza.sms_gateway.modules.GestionPlatillas.application.services",
            "com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.inbound.rest",
            "com.essenza.sms_gateway.modules.INALAMBRIA.application.services",
            "com.essenza.sms_gateway.modules.INALAMBRIA.infrastructure.inbound.rest",
            "com.essenza.sms_gateway.modules.SmsCore.application.services",
            "com.essenza.sms_gateway.modules.SmsCore.infrastructure.inbound.rest",
            "com.essenza.sms_gateway.modules.Mock.application.services",
            "com.essenza.sms_gateway.modules.Mock.infrastructure.inbound.rest"
    })
    static class ApplicationLayer {
    }
}

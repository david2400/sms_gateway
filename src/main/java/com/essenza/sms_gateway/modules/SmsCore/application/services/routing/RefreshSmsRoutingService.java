package com.essenza.sms_gateway.modules.SmsCore.application.services.routing;

import com.essenza.sms_gateway.modules.SmsCore.application.input.routing.RefreshSmsRoutingUseCase;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.ProviderServiceCatalogPort;
import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.RoutingPolicyPort;
import com.essenza.sms_gateway.shared.common.sms.spi.SmsTemplatePort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RefreshSmsRoutingService implements RefreshSmsRoutingUseCase {

    private final RoutingPolicyPort routingPolicy;
    private final ProviderServiceCatalogPort serviceCatalog;
    /** Lo implementa GestionPlatillas; vacío si el módulo no está. */
    private final Optional<SmsTemplatePort> templates;

    @Override
    public void refresh() {
        routingPolicy.refresh();
        serviceCatalog.refresh();
        templates.ifPresent(SmsTemplatePort::refresh);
    }
}

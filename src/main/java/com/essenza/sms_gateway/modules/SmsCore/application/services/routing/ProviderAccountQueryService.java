package com.essenza.sms_gateway.modules.SmsCore.application.services.routing;

import com.essenza.sms_gateway.modules.SmsCore.application.output.repository.ProviderAccountQueryPort;
import com.essenza.sms_gateway.shared.common.sms.model.ProviderAccount;
import com.essenza.sms_gateway.shared.common.sms.spi.ProviderAccountQuerySpi;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** Fachada del catálogo de cuentas para módulos de proveedor. */
@Service
@RequiredArgsConstructor
public class ProviderAccountQueryService implements ProviderAccountQuerySpi {

    private final ProviderAccountQueryPort accounts;

    @Override
    public Optional<ProviderAccount> findActive(String providerCode, String accountCode) {
        return accounts.findActive(providerCode, accountCode);
    }

    @Override
    public Optional<ProviderAccount> findFirstActive(String providerCode) {
        return accounts.findFirstActive(providerCode);
    }
}

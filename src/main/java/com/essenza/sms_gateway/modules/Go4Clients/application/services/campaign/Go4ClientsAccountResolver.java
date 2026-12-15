package com.essenza.sms_gateway.modules.Go4Clients.application.services.campaign;

import com.essenza.sms_gateway.modules.Go4Clients.domain.model.Go4ClientsCampaignResult;
import com.essenza.sms_gateway.modules.SmsCore.domain.model.ProviderAccount;
import com.essenza.sms_gateway.modules.SmsCore.domain.ports.ProviderAccountQueryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class Go4ClientsAccountResolver {

    private static final String PROVIDER_CODE = "GO4CLIENTS";

    private final ProviderAccountQueryPort accountQuery;

    public Optional<ProviderAccount> resolve(String cuenta) {
        return cuenta == null || cuenta.isBlank()
                ? accountQuery.findFirstActive(PROVIDER_CODE)
                : accountQuery.findActive(PROVIDER_CODE, cuenta.trim());
    }

    public Go4ClientsCampaignResult noAccount(String cuenta) {
        return Go4ClientsCampaignResult.failure(cuenta, null, Go4ClientsCampaignResult.ERROR_SIN_CUENTA,
                cuenta == null || cuenta.isBlank()
                        ? "No hay cuentas activas de Go4Clients en sms_cuenta"
                        : "La cuenta " + cuenta + " no existe, está inactiva o no es de Go4Clients");
    }
}

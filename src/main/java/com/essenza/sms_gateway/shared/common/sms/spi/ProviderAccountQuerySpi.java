package com.essenza.sms_gateway.shared.common.sms.spi;

import com.essenza.sms_gateway.shared.common.sms.model.ProviderAccount;

import java.util.Optional;

/** Fachada compartida del dueño del catálogo de cuentas para operaciones específicas de proveedores. */
public interface ProviderAccountQuerySpi {

    Optional<ProviderAccount> findActive(String providerCode, String accountCode);

    Optional<ProviderAccount> findFirstActive(String providerCode);
}

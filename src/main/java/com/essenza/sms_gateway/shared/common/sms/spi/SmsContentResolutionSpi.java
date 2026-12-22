package com.essenza.sms_gateway.shared.common.sms.spi;

import com.essenza.sms_gateway.shared.common.sms.model.MessageType;
import com.essenza.sms_gateway.shared.common.sms.model.ResolvedContent;

import java.util.List;
import java.util.Map;

/** Fachada compartida para resolver texto directo o contenido basado en plantillas. */
public interface SmsContentResolutionSpi {

    ResolvedContent resolve(String message, String templateCode, Map<String, String> variables, MessageType requestedType);

    ResolvedContent resolveBatch(String message, String templateCode, Map<String, String> globalVariables,
                                 List<Map<String, String>> perDestination, MessageType requestedType);
}

package com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla;

import com.essenza.sms_gateway.shared.common.sms.model.MessageType;
import com.essenza.sms_gateway.shared.common.sms.model.ResolvedContent;

import java.util.List;
import java.util.Map;

/** Caso de uso interno para resolver plantillas compiladas en contenido listo para envío. */
public interface ResolverContenidoPlantillaUseCase {

    ResolvedContent resolve(String templateCode, Map<String, String> variables, MessageType requestedType);

    ResolvedContent resolveBatch(String templateCode, Map<String, String> globalVariables,
                                 List<Map<String, String>> perDestination, MessageType requestedType);

    void refresh();
}

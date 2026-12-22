package com.essenza.sms_gateway.shared.common.sms.model;

/**
 * Canal físico por el que sale un mensaje. Un {@link MessageType} tiene exactamente un canal;
 * nuevos canales (ej. WhatsApp, EMAIL) se agregan aquí sin cambiar la persistencia.
 */
public enum CanalMensaje {
    SMS,
    WHATSAPP
}

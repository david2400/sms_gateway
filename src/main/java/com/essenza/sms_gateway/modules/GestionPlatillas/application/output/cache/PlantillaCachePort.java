package com.essenza.sms_gateway.modules.GestionPlatillas.application.output.cache;

/** Invalida la caché de plantillas compiladas cuando cambia la configuración. */
public interface PlantillaCachePort {
    /** Programa la invalidación para después del commit de la transacción en curso. */
    void invalidarAlConfirmar();
}

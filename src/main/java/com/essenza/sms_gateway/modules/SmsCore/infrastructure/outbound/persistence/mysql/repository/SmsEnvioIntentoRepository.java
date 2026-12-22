package com.essenza.sms_gateway.modules.SmsCore.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.sms_gateway.modules.SmsCore.infrastructure.outbound.persistence.mysql.entity.SmsEnvioIntentoEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SmsEnvioIntentoRepository extends JpaRepository<SmsEnvioIntentoEntity, Long> {

    @EntityGraph(attributePaths = {"proveedor", "cuenta"})
    List<SmsEnvioIntentoEntity> findByEnvio_UuidOrderByIdSmsEnvioIntentoAsc(UUID envioId);
}

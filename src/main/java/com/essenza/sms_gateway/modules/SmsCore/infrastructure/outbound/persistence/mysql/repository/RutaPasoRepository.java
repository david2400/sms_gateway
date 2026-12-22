package com.essenza.sms_gateway.modules.SmsCore.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.sms_gateway.modules.SmsCore.infrastructure.outbound.persistence.mysql.entity.RutaPasoEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RutaPasoRepository extends JpaRepository<RutaPasoEntity, Long> {

    @EntityGraph(attributePaths = {"cuenta", "cuenta.proveedor"})
    List<RutaPasoEntity> findByRuta_IdRutaAndEliminadoFalseOrderByOrdenAsc(Long rutaId);
}

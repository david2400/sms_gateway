package com.essenza.sms_gateway.modules.SmsCore.infrastructure.outbound.persistence.mysql.repository;

import com.essenza.sms_gateway.modules.SmsCore.infrastructure.outbound.persistence.mysql.entity.ProveedorEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProveedorRepository extends JpaRepository<ProveedorEntity, Long> {

    Optional<ProveedorEntity> findByCodigo(String codigo);
}

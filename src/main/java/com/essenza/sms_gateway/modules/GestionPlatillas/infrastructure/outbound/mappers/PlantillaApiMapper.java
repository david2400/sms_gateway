package com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.outbound.mappers;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.mapper.PlantillaApiMapperPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaRequest;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaVariableRequest;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.dto.plantilla.PlantillaVariableResponse;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.Plantilla;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.PlantillaVariable;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** Mapper MapStruct de la frontera API de plantillas. */
@Mapper(componentModel = "spring", builder = @Builder(disableBuilder = true), unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PlantillaApiMapper extends PlantillaApiMapperPort {

    @Override
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "tipoMensajeId", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "fechaModificacion", ignore = true)
    @Mapping(target = "eliminado", ignore = true)
    @Mapping(target = "usrCrea", ignore = true)
    @Mapping(target = "usrMod", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Plantilla toModel(PlantillaRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "orden", ignore = true)
    PlantillaVariable toModel(PlantillaVariableRequest request);

    @Override
    @Mapping(target = "fechaCreacion", ignore = true)
    PlantillaResponse toResponse(Plantilla plantilla);

    PlantillaVariableResponse toResponse(PlantillaVariable variable);

    default LocalDateTime toLocalDateTime(Instant instant) {
        return instant == null ? null : LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
    }
}

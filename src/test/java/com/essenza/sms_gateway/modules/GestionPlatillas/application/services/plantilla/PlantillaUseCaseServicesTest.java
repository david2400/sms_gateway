package com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla;

import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ActualizarPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.CambiarEstadoPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.CrearPlantillaUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.input.plantilla.ListarPlantillasUseCase;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.services.plantilla.*;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.exception.PlantillaNoEncontradaException;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.CompiledTemplate;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.Plantilla;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.model.TemplateVariable;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.repository.PlantillaAdminPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.application.output.repository.PlantillaQueryPort;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.services.TemplateParser;
import com.essenza.sms_gateway.modules.GestionPlatillas.domain.services.TemplateRenderer;
import com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.inbound.rest.PlantillaAdminController;
import com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.inbound.rest.PlantillaController;
import com.essenza.sms_gateway.modules.GestionPlatillas.infrastructure.outbound.mappers.PlantillaApiMapper;
import com.essenza.sms_gateway.shared.common.sms.exception.SmsContenidoException;
import com.essenza.sms_gateway.shared.common.sms.model.MessageType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PlantillaUseCaseServicesTest {

    private final PlantillaQueryPort queries = mock(PlantillaQueryPort.class);
    private final PlantillaAdminPort admin = mock(PlantillaAdminPort.class);
    private final PlantillaApiMapper mapper = Mappers.getMapper(PlantillaApiMapper.class);
    private final CompiledTemplate template = TemplateParser.compile(1L, "SALUDO", "Saludo", MessageType.NORMAL, 3,
            "Hola {{nombre}}", List.of(TemplateVariable.builder().name("nombre").build()));
    private final DescribirPlantillaService describe = new DescribirPlantillaService(queries);
    private final PrevisualizarPlantillaService preview = new PrevisualizarPlantillaService(queries, new TemplateRenderer());
    private final ObtenerPlantillaPorIdService byId = new ObtenerPlantillaPorIdService(admin, mapper);
    private final ObtenerPlantillaPorCodigoService byCode = new ObtenerPlantillaPorCodigoService(admin, mapper);

    @Test
    void describesTemplateAndRequiredVariables() {
        when(queries.findActive("saludo")).thenReturn(Optional.of(template));
        var response = describe.describe("saludo");
        assertEquals("SALUDO", response.getCodigo());
        assertEquals(3, response.getVersion());
        assertEquals("Hola {{nombre}}", response.getContenido());
        assertEquals("nombre", response.getVariables().get(0).getNombre());
        assertTrue(response.getVariables().get(0).isObligatoria());
    }

    @Test
    void previewsUsingStrictRenderer() {
        when(queries.findActive("SALUDO")).thenReturn(Optional.of(template));
        var response = preview.preview("SALUDO", Map.of("nombre", "Ana"));
        assertEquals("Hola Ana", response.getTexto());
        assertEquals(8, response.getLongitud());
        assertEquals(1, response.getPartes());
        assertThrows(SmsContenidoException.class, () -> preview.preview("SALUDO", Map.of()));
        assertThrows(SmsContenidoException.class, () -> preview.preview("SALUDO", Map.of("nombre", "Ana", "extra", "x")));
    }

    @Test
    void inactiveOrMissingTemplatePreservesError() {
        var definitionError = assertThrows(SmsContenidoException.class, () -> describe.describe("missing"));
        var previewError = assertThrows(SmsContenidoException.class, () -> preview.preview("missing", Map.of()));
        assertEquals(SmsContenidoException.PLANTILLA_NO_ENCONTRADA, definitionError.getCodigo());
        assertEquals(definitionError.getCodigo(), previewError.getCodigo());
    }

    @Test
    void looksUpByIdAndNormalizedCode() {
        var plantilla = new Plantilla();
        plantilla.setId(7L);
        plantilla.setCodigo("SALUDO");
        when(admin.findById(7L)).thenReturn(Optional.of(plantilla));
        when(admin.findByCodigo("SALUDO")).thenReturn(Optional.of(plantilla));

        assertEquals(7L, byId.obtener(7L).getId());
        assertEquals("SALUDO", byCode.obtenerPorCodigo(" saludo ").getCodigo());
        verify(admin).findById(7L);
        verify(admin).findByCodigo("SALUDO");
        verifyNoMoreInteractions(admin);
    }

    @Test
    void missingAdminTemplatePreservesError() {
        assertEquals("No existe la plantilla 9", assertThrows(PlantillaNoEncontradaException.class,
                () -> byId.obtener(9L)).getMessage());
        assertEquals("No existe la plantilla MISSING", assertThrows(PlantillaNoEncontradaException.class,
                () -> byCode.obtenerPorCodigo(" missing ")).getMessage());
    }

    @Test
    void compatibilityFacadesDelegate() {
        when(queries.findActive("SALUDO")).thenReturn(Optional.of(template));
        var consultas = new ConsultarPlantillaService(describe, preview);
        assertEquals("SALUDO", consultas.describe("SALUDO").getCodigo());
        assertEquals("Hola Ana", consultas.preview("SALUDO", Map.of("nombre", "Ana")).getTexto());
        var obtener = new ObtenerPlantillaService(byId, byCode);
        assertThrows(PlantillaNoEncontradaException.class, () -> obtener.obtener(4L));
        assertThrows(PlantillaNoEncontradaException.class, () -> obtener.obtenerPorCodigo("missing"));
    }

    @Test
    void publicControllerKeepsRoutesAndValidation() throws Exception {
        when(queries.findActive("SALUDO")).thenReturn(Optional.of(template));
        var mvc = MockMvcBuilders.standaloneSetup(new PlantillaController(describe, preview)).build();
        mvc.perform(get("/v1/sms/plantillas/SALUDO"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.codigo").value("SALUDO"));
        mvc.perform(post("/v1/sms/plantillas/SALUDO/previsualizar").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"variables\":{\"nombre\":\"Ana\"}}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.texto").value("Hola Ana"));
    }

    @Test
    void adminControllerUsesSeparateIdAndCodeQueries() throws Exception {
        var plantilla = new Plantilla();
        plantilla.setId(7L);
        plantilla.setCodigo("SALUDO");
        when(admin.findById(7L)).thenReturn(Optional.of(plantilla));
        when(admin.findByCodigo("SALUDO")).thenReturn(Optional.of(plantilla));
        var mvc = MockMvcBuilders.standaloneSetup(new PlantillaAdminController(
                mock(ListarPlantillasUseCase.class), byId, byCode, mock(CrearPlantillaUseCase.class),
                mock(ActualizarPlantillaUseCase.class), mock(CambiarEstadoPlantillaUseCase.class))).build();
        mvc.perform(get("/v1/sms/admin/plantillas/7")).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(7));
        mvc.perform(get("/v1/sms/admin/plantillas/codigo/SALUDO"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.codigo").value("SALUDO"));
        verify(admin).findById(7L);
        verify(admin).findByCodigo("SALUDO");
    }
}

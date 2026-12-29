package com.example.App.controller;

import com.example.App.dto.direccion.DireccionRequestDto;
import com.example.App.dto.direccion.DireccionResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.exception.ResourceNotFoundException;
import com.example.App.security.JwtService;
import com.example.App.service.DireccionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DireccionController.class)
@AutoConfigureMockMvc(addFilters = false)
class DireccionControllerTest {

    private static final String EMAIL_USUARIO = "ana@tienda.com";

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private DireccionService direccionService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private DireccionRequestDto sampleRequestDto;
    private DireccionResponseDto sampleResponseDto;

    @BeforeEach
    void setUp() {
        sampleRequestDto = new DireccionRequestDto(
                "Casa",
                "Calle Mayor 1",
                "Valencia",
                "Valencia",
                "46001",
                "España"
        );

        sampleResponseDto = new DireccionResponseDto(
                10L,
                "Casa",
                "Calle Mayor 1",
                "Valencia",
                "Valencia",
                "46001",
                "España",
                true
        );
    }

    private UsernamePasswordAuthenticationToken authUser() {
        return new UsernamePasswordAuthenticationToken(EMAIL_USUARIO, null);
    }

    @Test
    void findAllDirecciones_CuandoAutenticado_DebeRetornar200YLista() throws Exception {
        when(direccionService.getDirecciones(EMAIL_USUARIO)).thenReturn(List.of(sampleResponseDto));

        mockMvc.perform(get("/api/v1/direcciones")
                        .principal(authUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].alias").value("Casa"))
                .andExpect(jsonPath("$[0].esPrincipal").value(true));

        verify(direccionService, times(1)).getDirecciones(EMAIL_USUARIO);
    }

    @Test
    void findAllDirecciones_CuandoUsuarioSinDirecciones_DebeRetornar200YListaVacia() throws Exception {
        when(direccionService.getDirecciones(EMAIL_USUARIO)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/direcciones")
                        .principal(authUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(direccionService, times(1)).getDirecciones(EMAIL_USUARIO);
    }

    @Test
    void findAllDirecciones_CuandoSinAutenticacion_DebeRetornar400() throws Exception {
        mockMvc.perform(get("/api/v1/direcciones"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Usuario no autenticado"));

        verify(direccionService, never()).getDirecciones(any());
    }

    @Test
    void saveDireccion_CuandoDatosValidos_DebeRetornar201YJson() throws Exception {
        when(direccionService.save(any(DireccionRequestDto.class), eq(EMAIL_USUARIO)))
                .thenReturn(sampleResponseDto);

        mockMvc.perform(post("/api/v1/direcciones")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.alias").value("Casa"))
                .andExpect(jsonPath("$.calle").value("Calle Mayor 1"))
                .andExpect(jsonPath("$.esPrincipal").value(true));

        verify(direccionService, times(1)).save(any(DireccionRequestDto.class), eq(EMAIL_USUARIO));
    }

    @Test
    void saveDireccion_CuandoAliasEsNulo_DebeRetornar201() throws Exception {
        DireccionRequestDto dtoSinAlias = new DireccionRequestDto(
                null, "Calle Colón 5", "Valencia", "Valencia", "46004", "España"
        );
        DireccionResponseDto respuestaSinAlias = new DireccionResponseDto(
                11L, null, "Calle Colón 5", "Valencia", "Valencia", "46004", "España", false
        );
        when(direccionService.save(any(DireccionRequestDto.class), eq(EMAIL_USUARIO)))
                .thenReturn(respuestaSinAlias);

        mockMvc.perform(post("/api/v1/direcciones")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoSinAlias)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.esPrincipal").value(false));

        verify(direccionService, times(1)).save(any(DireccionRequestDto.class), eq(EMAIL_USUARIO));
    }

    @Test
    void saveDireccion_CuandoCamposInvalidos_DebeRetornar400YErrores() throws Exception {
        DireccionRequestDto dtoInvalido = new DireccionRequestDto(
                "Casa", "", "Valencia", "Valencia", "12", "España"
        );

        mockMvc.perform(post("/api/v1/direcciones")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.calle").exists())
                .andExpect(jsonPath("$.errores.codigoPostal").exists());

        verify(direccionService, never()).save(any(), any());
    }

    @Test
    void saveDireccion_CuandoAliasSuperaLongitudMaxima_DebeRetornar400() throws Exception {
        DireccionRequestDto dtoAliasLargo = new DireccionRequestDto(
                "A".repeat(31), "Calle Mayor 1", "Valencia", "Valencia", "46001", "España"
        );

        mockMvc.perform(post("/api/v1/direcciones")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoAliasLargo)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.alias").exists());

        verify(direccionService, never()).save(any(), any());
    }

    @Test
    void saveDireccion_CuandoSinAutenticacion_DebeRetornar400() throws Exception {
        mockMvc.perform(post("/api/v1/direcciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(sampleRequestDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Usuario no autenticado"));

        verify(direccionService, never()).save(any(), any());
    }

    @Test
    void marcarPrincipal_CuandoDatosValidos_DebeRetornar200YJson() throws Exception {
        DireccionResponseDto principalActualizada = new DireccionResponseDto(
                11L, "Oficina", "Av. Aragón 20", "Valencia", "Valencia", "46010", "España", true
        );
        when(direccionService.marcarPrincipal(11L, EMAIL_USUARIO)).thenReturn(principalActualizada);

        mockMvc.perform(patch("/api/v1/direcciones/{id}/principal", 11L)
                        .principal(authUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(11))
                .andExpect(jsonPath("$.esPrincipal").value(true));

        verify(direccionService, times(1)).marcarPrincipal(11L, EMAIL_USUARIO);
    }

    @Test
    void marcarPrincipal_CuandoIdNoPositivo_DebeRetornar400() throws Exception {
        mockMvc.perform(patch("/api/v1/direcciones/{id}/principal", 0)
                        .principal(authUser()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(direccionService, never()).marcarPrincipal(any(), any());
    }

    @Test
    void marcarPrincipal_CuandoDireccionNoExiste_DebeRetornar404() throws Exception {
        when(direccionService.marcarPrincipal(99L, EMAIL_USUARIO))
                .thenThrow(new ResourceNotFoundException("Dirección no encontrada con el id: 99"));

        mockMvc.perform(patch("/api/v1/direcciones/{id}/principal", 99L)
                        .principal(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Dirección no encontrada con el id: 99"));

        verify(direccionService, times(1)).marcarPrincipal(99L, EMAIL_USUARIO);
    }

    @Test
    void marcarPrincipal_CuandoDireccionAjena_DebeRetornar400() throws Exception {
        when(direccionService.marcarPrincipal(99L, EMAIL_USUARIO))
                .thenThrow(new BadRequestException("La dirección no pertenece al usuario autenticado"));

        mockMvc.perform(patch("/api/v1/direcciones/{id}/principal", 99L)
                        .principal(authUser()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("La dirección no pertenece al usuario autenticado"));

        verify(direccionService, times(1)).marcarPrincipal(99L, EMAIL_USUARIO);
    }

    @Test
    void marcarPrincipal_CuandoSinAutenticacion_DebeRetornar400() throws Exception {
        mockMvc.perform(patch("/api/v1/direcciones/{id}/principal", 11L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Usuario no autenticado"));

        verify(direccionService, never()).marcarPrincipal(any(), any());
    }

    @Test
    void deleteDireccion_CuandoDatosValidos_DebeRetornar204() throws Exception {
        mockMvc.perform(delete("/api/v1/direcciones/{id}",10L).principal(authUser())).andExpect(status().isNoContent());
        verify(direccionService,times(1)).eliminarDireccion(10L, EMAIL_USUARIO);
    }

    @Test
    void deleteDireccion_CuandoIdNoPositivo_DebeRetornar400() throws Exception {
        mockMvc.perform(delete("/api/v1/direcciones/{id}", 0)
                        .principal(authUser()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(direccionService, never()).eliminarDireccion(any(), any());
    }

    @Test
    void deleteDireccion_CuandoDireccionNoExiste_DebeRetornar404() throws Exception {
        doThrow(new ResourceNotFoundException("Dirección no encontrada con el id: 99"))
                .when(direccionService).eliminarDireccion(99L, EMAIL_USUARIO);

        mockMvc.perform(delete("/api/v1/direcciones/{id}", 99L)
                        .principal(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Dirección no encontrada con el id: 99"));

        verify(direccionService, times(1)).eliminarDireccion(99L, EMAIL_USUARIO);
    }

    @Test
    void deleteDireccion_CuandoDireccionAjena_DebeRetornar400() throws Exception {
        doThrow(new BadRequestException("La dirección no pertenece al usuario autenticado"))
                .when(direccionService).eliminarDireccion(99L, EMAIL_USUARIO);

        mockMvc.perform(delete("/api/v1/direcciones/{id}", 99L)
                        .principal(authUser()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("La dirección no pertenece al usuario autenticado"));

        verify(direccionService, times(1)).eliminarDireccion(99L, EMAIL_USUARIO);
    }

    @Test
    void deleteDireccion_CuandoSinAutenticacion_DebeRetornar400() throws Exception {
        mockMvc.perform(delete("/api/v1/direcciones/{id}", 10L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Usuario no autenticado"));

        verify(direccionService, never()).eliminarDireccion(any(), any());
    }
}

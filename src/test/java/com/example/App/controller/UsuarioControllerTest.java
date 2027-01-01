package com.example.App.controller;

import com.example.App.dto.usuario.PasswordChangeRequestDto;
import com.example.App.dto.usuario.PerfilUpdateRequestDto;
import com.example.App.dto.usuario.UsuarioResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.exception.ResourceNotFoundException;
import com.example.App.security.JwtService;
import com.example.App.service.UsuarioService;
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

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
class UsuarioControllerTest {

    private static final String EMAIL_USUARIO = "ana@tienda.com";

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @MockitoBean
    private UsuarioService usuarioService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private UsuarioResponseDto sampleResponseDto;

    @BeforeEach
    void setUp() {
        sampleResponseDto = new UsuarioResponseDto(
                1L,
                "Ana",
                "López",
                EMAIL_USUARIO,
                "USUARIO",
                LocalDate.of(1998, 5, 12)
        );
    }

    private UsernamePasswordAuthenticationToken authUser() {
        return new UsernamePasswordAuthenticationToken(EMAIL_USUARIO, null);
    }

    @Test
    void getPerfil_CuandoAutenticado_DebeRetornar200YJson() throws Exception {
        when(usuarioService.getPerfil(EMAIL_USUARIO)).thenReturn(sampleResponseDto);

        mockMvc.perform(get("/api/v1/usuarios/me").principal(authUser()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.nombre").value("Ana"))
                .andExpect(jsonPath("$.apellido").value("López"))
                .andExpect(jsonPath("$.email").value(EMAIL_USUARIO))
                .andExpect(jsonPath("$.rol").value("USUARIO"))
                .andExpect(jsonPath("$.fechaNacimiento").value("1998-05-12"));

        verify(usuarioService, times(1)).getPerfil(EMAIL_USUARIO);
    }

    @Test
    void getPerfil_CuandoSinAutenticacion_DebeRetornar400() throws Exception {
        mockMvc.perform(get("/api/v1/usuarios/me"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Usuario no autenticado"));

        verify(usuarioService, never()).getPerfil(any());
    }

    @Test
    void getPerfil_CuandoUsuarioNoExiste_DebeRetornar404() throws Exception {
        when(usuarioService.getPerfil(EMAIL_USUARIO))
                .thenThrow(new ResourceNotFoundException("Usuario no encontrado con el email: " + EMAIL_USUARIO));

        mockMvc.perform(get("/api/v1/usuarios/me").principal(authUser()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updatePerfil_CuandoDatosValidos_DebeRetornar200YJson() throws Exception {
        PerfilUpdateRequestDto dto = new PerfilUpdateRequestDto("Ana María", "López", LocalDate.of(1998, 5, 12));
        UsuarioResponseDto actualizado = new UsuarioResponseDto(
                1L, "Ana María", "López", EMAIL_USUARIO, "USUARIO", LocalDate.of(1998, 5, 12)
        );
        when(usuarioService.updatePerfil(eq(EMAIL_USUARIO), any(PerfilUpdateRequestDto.class)))
                .thenReturn(actualizado);

        mockMvc.perform(put("/api/v1/usuarios/me")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana María"));

        verify(usuarioService, times(1)).updatePerfil(eq(EMAIL_USUARIO), any(PerfilUpdateRequestDto.class));
    }

    @Test
    void updatePerfil_CuandoCamposInvalidos_DebeRetornar400YErrores() throws Exception {
        PerfilUpdateRequestDto dtoInvalido = new PerfilUpdateRequestDto("", "A", LocalDate.now().plusDays(1));

        mockMvc.perform(put("/api/v1/usuarios/me")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errores.nombre").value("El nombre es obligatorio"))
                .andExpect(jsonPath("$.errores.apellido").exists())
                .andExpect(jsonPath("$.errores.fechaNacimiento").exists());

        verify(usuarioService, never()).updatePerfil(any(), any());
    }

    @Test
    void updatePerfil_CuandoSinAutenticacion_DebeRetornar400() throws Exception {
        PerfilUpdateRequestDto dto = new PerfilUpdateRequestDto("Ana", "López", null);

        mockMvc.perform(put("/api/v1/usuarios/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Usuario no autenticado"));

        verify(usuarioService, never()).updatePerfil(any(), any());
    }

    @Test
    void cambiarPassword_CuandoDatosValidos_DebeRetornar204() throws Exception {
        PasswordChangeRequestDto dto = new PasswordChangeRequestDto("Actual123!", "Nueva456!");

        mockMvc.perform(patch("/api/v1/usuarios/me/password")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());

        verify(usuarioService, times(1)).cambiarPassword(eq(EMAIL_USUARIO), any(PasswordChangeRequestDto.class));
    }

    @Test
    void cambiarPassword_CuandoPasswordActualIncorrecta_DebeRetornar400() throws Exception {
        PasswordChangeRequestDto dto = new PasswordChangeRequestDto("Mal!", "Nueva456!");
        doThrow(new BadRequestException("La contraseña actual es incorrecta"))
                .when(usuarioService).cambiarPassword(eq(EMAIL_USUARIO), any(PasswordChangeRequestDto.class));

        mockMvc.perform(patch("/api/v1/usuarios/me/password")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La contraseña actual es incorrecta"));
    }

    @Test
    void cambiarPassword_CuandoCamposInvalidos_DebeRetornar400YErrores() throws Exception {
        PasswordChangeRequestDto dtoInvalido = new PasswordChangeRequestDto("", "123");

        mockMvc.perform(patch("/api/v1/usuarios/me/password")
                        .principal(authUser())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dtoInvalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.passwordActual").value("La contraseña actual es obligatoria"))
                .andExpect(jsonPath("$.errores.passwordNueva").exists());

        verify(usuarioService, never()).cambiarPassword(any(), any());
    }

    @Test
    void cambiarPassword_CuandoSinAutenticacion_DebeRetornar400() throws Exception {
        PasswordChangeRequestDto dto = new PasswordChangeRequestDto("Actual123!", "Nueva456!");

        mockMvc.perform(patch("/api/v1/usuarios/me/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Usuario no autenticado"));

        verify(usuarioService, never()).cambiarPassword(any(), any());
    }

    @Test
    void eliminarCuenta_CuandoAutenticado_DebeRetornar204() throws Exception {
        mockMvc.perform(delete("/api/v1/usuarios/me").principal(authUser()))
                .andExpect(status().isNoContent());

        verify(usuarioService, times(1)).eliminarCuenta(EMAIL_USUARIO);
    }

    @Test
    void eliminarCuenta_CuandoServicioLanzaBadRequest_DebeRetornar400() throws Exception {
        doThrow(new BadRequestException("No se puede eliminar la cuenta"))
                .when(usuarioService).eliminarCuenta(EMAIL_USUARIO);

        mockMvc.perform(delete("/api/v1/usuarios/me").principal(authUser()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(usuarioService, times(1)).eliminarCuenta(EMAIL_USUARIO);
    }

    @Test
    void eliminarCuentaPorId_CuandoExiste_DebeRetornar204() throws Exception {
        Long id = 1L;

        mockMvc.perform(delete("/api/v1/usuarios/{id}", id))
                .andExpect(status().isNoContent());

        verify(usuarioService, times(1)).eliminarCuentaPorId(id);
    }

    @Test
    void eliminarCuentaPorId_CuandoUsuarioNoExiste_DebeRetornar404() throws Exception {
        Long id = 99L;
        doThrow(new ResourceNotFoundException("Usuario no encontrado con el id: " + id))
                .when(usuarioService).eliminarCuentaPorId(id);

        mockMvc.perform(delete("/api/v1/usuarios/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));

        verify(usuarioService, times(1)).eliminarCuentaPorId(id);
    }
}

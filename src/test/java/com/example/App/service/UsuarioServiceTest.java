package com.example.App.service;

import com.example.App.dto.usuario.PasswordChangeRequestDto;
import com.example.App.dto.usuario.PerfilUpdateRequestDto;
import com.example.App.dto.usuario.UsuarioResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.exception.ResourceNotFoundException;
import com.example.App.model.Tipo;
import com.example.App.model.Usuario;
import com.example.App.repository.PedidoRepository;
import com.example.App.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id(1L)
                .nombre("Ana")
                .apellido("López")
                .email("ana@tienda.com")
                .password("$2a$10$hashActual")
                .tipo(Tipo.USUARIO)
                .fechaNacimiento(LocalDate.of(1998, 5, 12))
                .build();
    }

    @Test
    void getPerfil_CuandoUsuarioExiste_DebeRetornarDto() {
        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));

        UsuarioResponseDto resultado = usuarioService.getPerfil("ana@tienda.com");

        assertNotNull(resultado);
        assertEquals(1L, resultado.id());
        assertEquals("Ana", resultado.nombre());
        assertEquals("López", resultado.apellido());
        assertEquals("ana@tienda.com", resultado.email());
        assertEquals("USUARIO", resultado.rol());
        assertEquals(LocalDate.of(1998, 5, 12), resultado.fechaNacimiento());
        verify(usuarioRepository, times(1)).findByEmail("ana@tienda.com");
    }

    @Test
    void getPerfil_CuandoUsuarioNoExiste_DebeLanzarResourceNotFoundException() {
        when(usuarioRepository.findByEmail("noexiste@tienda.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> usuarioService.getPerfil("noexiste@tienda.com"));
    }

    @Test
    void updatePerfil_CuandoDatosValidos_DebeLimpiarEspaciosYActualizar() {
        LocalDate nuevaFecha = LocalDate.of(1999, 8, 20);
        PerfilUpdateRequestDto dto = new PerfilUpdateRequestDto("  Ana María  ", "  López Pérez  ", nuevaFecha);

        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        UsuarioResponseDto resultado = usuarioService.updatePerfil("ana@tienda.com", dto);

        assertEquals("Ana María", resultado.nombre());
        assertEquals("López Pérez", resultado.apellido());
        assertEquals(nuevaFecha, resultado.fechaNacimiento());
        assertEquals("ana@tienda.com", resultado.email());
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void updatePerfil_CuandoUsuarioNoExiste_DebeLanzarResourceNotFoundException() {
        PerfilUpdateRequestDto dto = new PerfilUpdateRequestDto("Ana", "López", null);
        when(usuarioRepository.findByEmail("noexiste@tienda.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> usuarioService.updatePerfil("noexiste@tienda.com", dto));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarPassword_CuandoDatosValidos_DebeCodificarYGuardar() {
        PasswordChangeRequestDto dto = new PasswordChangeRequestDto("Actual123!", "Nueva456!");

        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("Actual123!", "$2a$10$hashActual")).thenReturn(true);
        when(passwordEncoder.matches("Nueva456!", "$2a$10$hashActual")).thenReturn(false);
        when(passwordEncoder.encode("Nueva456!")).thenReturn("$2a$10$nuevoHash");

        usuarioService.cambiarPassword("ana@tienda.com", dto);

        assertEquals("$2a$10$nuevoHash", usuario.getPassword());
        verify(usuarioRepository, times(1)).save(usuario);
    }

    @Test
    void cambiarPassword_CuandoPasswordActualEsIncorrecta_DebeLanzarBadRequestException() {
        PasswordChangeRequestDto dto = new PasswordChangeRequestDto("Incorrecta!", "Nueva456!");

        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("Incorrecta!", "$2a$10$hashActual")).thenReturn(false);

        assertThrows(BadRequestException.class,
                () -> usuarioService.cambiarPassword("ana@tienda.com", dto));

        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarPassword_CuandoNuevaPasswordEsIgualALaActual_DebeLanzarBadRequestException() {
        PasswordChangeRequestDto dto = new PasswordChangeRequestDto("Actual123!", "Actual123!");

        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("Actual123!", "$2a$10$hashActual")).thenReturn(true);

        assertThrows(BadRequestException.class,
                () -> usuarioService.cambiarPassword("ana@tienda.com", dto));

        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void cambiarPassword_CuandoUsuarioNoExiste_DebeLanzarResourceNotFoundException() {
        PasswordChangeRequestDto dto = new PasswordChangeRequestDto("Actual123!", "Nueva456!");
        when(usuarioRepository.findByEmail("noexiste@tienda.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> usuarioService.cambiarPassword("noexiste@tienda.com", dto));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void eliminarCuenta_CuandoActivoYSinPedidosEnCurso_DebeDesactivarYGuardar() {
        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));
        when(pedidoRepository.algunpedidosegunestados(eq(1L), anyList())).thenReturn(false);

        usuarioService.eliminarCuenta("ana@tienda.com");

        assertFalse(usuario.isActivo());
        assertNotNull(usuario.getFechaBaja());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void eliminarCuenta_CuandoYaEstaInactivo_DebeLanzarBadRequestYSinGuardar() {
        usuario.setActivo(false);
        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));

        assertThrows(BadRequestException.class, () -> usuarioService.eliminarCuenta("ana@tienda.com"));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void eliminarCuenta_CuandoTienePedidosEnCurso_DebeLanzarBadRequestYSinGuardar() {
        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));
        when(pedidoRepository.algunpedidosegunestados(eq(1L), anyList())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> usuarioService.eliminarCuenta("ana@tienda.com"));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void eliminarCuenta_CuandoEsUnicoAdminActivo_DebeLanzarBadRequestYSinGuardar() {
        usuario.setTipo(Tipo.ADMIN);
        when(usuarioRepository.findByEmail("ana@tienda.com")).thenReturn(Optional.of(usuario));
        when(pedidoRepository.algunpedidosegunestados(eq(1L), anyList())).thenReturn(false);
        when(usuarioRepository.totaladmin()).thenReturn(1L);

        assertThrows(BadRequestException.class, () -> usuarioService.eliminarCuenta("ana@tienda.com"));

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void eliminarCuentaPorId_CuandoAdminYHayMasAdministradores_DebeDesactivarYGuardar() {
        usuario.setTipo(Tipo.ADMIN);
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(pedidoRepository.algunpedidosegunestados(eq(1L), anyList())).thenReturn(false);
        when(usuarioRepository.totaladmin()).thenReturn(2L);

        usuarioService.eliminarCuentaPorId(1L);

        assertFalse(usuario.isActivo());
        assertNotNull(usuario.getFechaBaja());
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void eliminarCuentaPorId_CuandoIdNoExiste_DebeLanzarResourceNotFoundException() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> usuarioService.eliminarCuentaPorId(99L));

        verify(usuarioRepository, never()).save(any());
    }
}

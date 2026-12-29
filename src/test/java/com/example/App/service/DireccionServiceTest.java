package com.example.App.service;

import com.example.App.dto.direccion.DireccionRequestDto;
import com.example.App.dto.direccion.DireccionResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.exception.ResourceNotFoundException;
import com.example.App.model.Direccion;
import com.example.App.model.Tipo;
import com.example.App.model.Usuario;
import com.example.App.repository.DireccionRepository;
import com.example.App.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DireccionServiceTest {

    @Mock
    private DireccionRepository direccionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private DireccionService direccionService;

    private Usuario usuario;
    private Usuario otroUsuario;
    private Direccion direccionPrincipal;
    private Direccion direccionSecundaria;
    private DireccionRequestDto requestDto;

    @BeforeEach
    void setUp() {
        usuario = Usuario.builder()
                .id(1L)
                .nombre("Ana")
                .apellido("López")
                .email("ana@tienda.com")
                .password("hash")
                .tipo(Tipo.USUARIO)
                .build();

        otroUsuario = Usuario.builder()
                .id(2L)
                .nombre("Carlos")
                .apellido("Ruiz")
                .email("carlos@tienda.com")
                .password("hash")
                .tipo(Tipo.USUARIO)
                .build();

        direccionPrincipal = Direccion.builder()
                .id(10L)
                .alias("Casa")
                .calle("Calle Mayor 1")
                .ciudad("Valencia")
                .provincia("Valencia")
                .codigoPostal("46001")
                .pais("España")
                .esPrincipal(true)
                .usuario(usuario)
                .build();

        direccionSecundaria = Direccion.builder()
                .id(11L)
                .alias("Oficina")
                .calle("Av. Aragón 20")
                .ciudad("Valencia")
                .provincia("Valencia")
                .codigoPostal("46010")
                .pais("España")
                .esPrincipal(false)
                .usuario(usuario)
                .build();

        requestDto = new DireccionRequestDto(
                "  Casa  ",
                "  Calle Mayor 1  ",
                " Valencia ",
                " Valencia ",
                " 46001 ",
                " España "
        );
    }

    private void mockSaveAsignandoId(long idAsignado) {
        when(direccionRepository.save(any(Direccion.class))).thenAnswer(invocation -> {
            Direccion d = invocation.getArgument(0);
            if (d.getId() == null) {
                d.setId(idAsignado);
            }
            return d;
        });
    }

    @Test
    void getDirecciones_CuandoUsuarioTieneDirecciones_DebeRetornarListaDtos() {
        when(direccionRepository.findDireccionesByEmail(usuario.getEmail()))
                .thenReturn(List.of(direccionPrincipal, direccionSecundaria));

        List<DireccionResponseDto> resultado = direccionService.getDirecciones(usuario.getEmail());

        assertEquals(2, resultado.size());
        assertEquals(10L, resultado.get(0).id());
        assertTrue(resultado.get(0).esPrincipal());
        assertEquals("Oficina", resultado.get(1).alias());
        assertFalse(resultado.get(1).esPrincipal());

        verify(direccionRepository, times(1)).findDireccionesByEmail(usuario.getEmail());
    }

    @Test
    void getDirecciones_CuandoUsuarioNoTieneDirecciones_DebeRetornarListaVacia() {
        when(direccionRepository.findDireccionesByEmail(usuario.getEmail())).thenReturn(List.of());

        List<DireccionResponseDto> resultado = direccionService.getDirecciones(usuario.getEmail());

        assertTrue(resultado.isEmpty());
        verify(direccionRepository, times(1)).findDireccionesByEmail(usuario.getEmail());
    }

    @Test
    void save_CuandoEsPrimeraDireccion_DebeGuardarComoPrincipalYLimpiarEspacios() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.existsByUsuarioIdAndActiva(usuario.getId(),true)).thenReturn(false);
        mockSaveAsignandoId(20L);

        DireccionResponseDto resultado = direccionService.save(requestDto, usuario.getEmail());

        assertNotNull(resultado);
        assertEquals(20L, resultado.id());
        assertEquals("Casa", resultado.alias());
        assertEquals("Calle Mayor 1", resultado.calle());
        assertEquals("46001", resultado.codigoPostal());
        assertTrue(resultado.esPrincipal());

        verify(direccionRepository, times(1)).existsByUsuarioIdAndActiva(usuario.getId(),true);
        verify(direccionRepository, times(1)).save(any(Direccion.class));
    }

    @Test
    void save_CuandoYaTieneDireccionYAliasEnBlanco_DebeGuardarNoPrincipalYAliasNull() {
        DireccionRequestDto dtoAliasBlanco = new DireccionRequestDto(
                "   ", "Calle Colón 5", "Valencia", "Valencia", "46004", "España"
        );
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.existsByUsuarioIdAndActiva(usuario.getId(),true)).thenReturn(true);
        mockSaveAsignandoId(21L);

        DireccionResponseDto resultado = direccionService.save(dtoAliasBlanco, usuario.getEmail());

        assertEquals(21L, resultado.id());
        assertNull(resultado.alias());
        assertFalse(resultado.esPrincipal());

        verify(direccionRepository, times(1)).save(any(Direccion.class));
    }

    @Test
    void save_CuandoUsuarioNoExiste_DebeLanzarResourceNotFoundException() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> direccionService.save(requestDto, usuario.getEmail()));

        verify(direccionRepository, never()).existsByUsuarioIdAndActiva(any(),anyBoolean());
        verify(direccionRepository, never()).save(any());
    }

    @Test
    void marcarPrincipal_CuandoDatosValidos_DebeDesmarcarAnteriorYMarcarNueva() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(11L)).thenReturn(Optional.of(direccionSecundaria));
        when(direccionRepository.findByUsuarioIdAndEsPrincipalTrue(usuario.getId()))
                .thenReturn(Optional.of(direccionPrincipal));
        mockSaveAsignandoId(11L);

        DireccionResponseDto resultado = direccionService.marcarPrincipal(11L, usuario.getEmail());

        assertTrue(resultado.esPrincipal());
        assertFalse(direccionPrincipal.isEsPrincipal());
        assertTrue(direccionSecundaria.isEsPrincipal());

        verify(direccionRepository, times(1)).findByUsuarioIdAndEsPrincipalTrue(usuario.getId());
        verify(direccionRepository, times(1)).save(direccionSecundaria);
    }

    @Test
    void marcarPrincipal_CuandoYaEsPrincipal_DebeRetornarSinConsultarNiGuardar() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(10L)).thenReturn(Optional.of(direccionPrincipal));

        DireccionResponseDto resultado = direccionService.marcarPrincipal(10L, usuario.getEmail());

        assertTrue(resultado.esPrincipal());
        assertEquals(10L, resultado.id());

        verify(direccionRepository, never()).findByUsuarioIdAndEsPrincipalTrue(any());
        verify(direccionRepository, never()).save(any());
    }

    @Test
    void marcarPrincipal_CuandoDireccionPerteneceAOtroUsuario_DebeLanzarBadRequestException() {
        Direccion direccionAjena = Direccion.builder()
                .id(99L)
                .calle("Calle Ajena 3")
                .ciudad("Madrid")
                .provincia("Madrid")
                .codigoPostal("28001")
                .pais("España")
                .esPrincipal(false)
                .usuario(otroUsuario)
                .build();

        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(99L)).thenReturn(Optional.of(direccionAjena));

        assertThrows(BadRequestException.class,
                () -> direccionService.marcarPrincipal(99L, usuario.getEmail()));

        assertFalse(direccionAjena.isEsPrincipal());
        verify(direccionRepository, never()).findByUsuarioIdAndEsPrincipalTrue(any());
        verify(direccionRepository, never()).save(any());
    }

    @Test
    void marcarPrincipal_CuandoDireccionNoExiste_DebeLanzarResourceNotFoundException() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> direccionService.marcarPrincipal(999L, usuario.getEmail()));

        verify(direccionRepository, never()).save(any());
    }

    @Test
    void eliminarDireccion_CuandoEsPrincipalYHayOtraActiva_DebeDesactivarYAscenderSucesora(){
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(10L)).thenReturn(Optional.of(direccionPrincipal));
        when(direccionRepository.findFirstByUsuarioIdAndActivaTrueAndIdNotOrderByIdDesc(usuario.getId(),10L)).thenReturn(Optional.of(direccionSecundaria));
        direccionService.eliminarDireccion(10L, usuario.getEmail());

        assertFalse(direccionPrincipal.isEsPrincipal());
        assertFalse(direccionPrincipal.isActiva());
        assertTrue(direccionSecundaria.isEsPrincipal());
        verify(direccionRepository, never()).delete(any());
        verify(direccionRepository, never()).deleteById(any());
    }

    @Test
    void marcarPrincipal_CuandoDireccionEstaInactiva_DebeLanzarBadRequestException() {
        direccionSecundaria.setActiva(false);
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(11L)).thenReturn(Optional.of(direccionSecundaria));

        assertThrows(BadRequestException.class,
                () -> direccionService.marcarPrincipal(11L, usuario.getEmail()));

        assertFalse(direccionSecundaria.isEsPrincipal());
        verify(direccionRepository, never()).findByUsuarioIdAndEsPrincipalTrue(any());
        verify(direccionRepository, never()).save(any());
    }

    @Test
    void eliminarDireccion_CuandoEsSecundaria_DebeDesactivarSinBuscarSucesora() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(11L)).thenReturn(Optional.of(direccionSecundaria));

        direccionService.eliminarDireccion(11L, usuario.getEmail());

        assertFalse(direccionSecundaria.isActiva());
        assertFalse(direccionSecundaria.isEsPrincipal());
        assertTrue(direccionPrincipal.isEsPrincipal());
        verify(direccionRepository, never()).findFirstByUsuarioIdAndActivaTrueAndIdNotOrderByIdDesc(any(), any());
        verify(direccionRepository, never()).deleteById(any());
    }

    @Test
    void eliminarDireccion_CuandoEsUltimaPrincipalSinSucesora_DebeDesactivarSinError() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(10L)).thenReturn(Optional.of(direccionPrincipal));
        when(direccionRepository.findFirstByUsuarioIdAndActivaTrueAndIdNotOrderByIdDesc(usuario.getId(), 10L))
                .thenReturn(Optional.empty());

        direccionService.eliminarDireccion(10L, usuario.getEmail());

        assertFalse(direccionPrincipal.isActiva());
        assertFalse(direccionPrincipal.isEsPrincipal());
        verify(direccionRepository, never()).deleteById(any());
    }

    @Test
    void eliminarDireccion_CuandoYaEstaInactiva_DebeSerIdempotente() {
        direccionSecundaria.setActiva(false);
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(11L)).thenReturn(Optional.of(direccionSecundaria));

        direccionService.eliminarDireccion(11L, usuario.getEmail());

        assertFalse(direccionSecundaria.isActiva());
        verify(direccionRepository, never()).findFirstByUsuarioIdAndActivaTrueAndIdNotOrderByIdDesc(any(), any());
        verify(direccionRepository, never()).deleteById(any());
    }

    @Test
    void eliminarDireccion_CuandoPerteneceAOtroUsuario_DebeLanzarBadRequestException() {
        Direccion direccionAjena = Direccion.builder()
                .id(99L)
                .calle("Calle Ajena 3")
                .ciudad("Madrid")
                .provincia("Madrid")
                .codigoPostal("28001")
                .pais("España")
                .esPrincipal(true)
                .usuario(otroUsuario)
                .build();

        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(99L)).thenReturn(Optional.of(direccionAjena));

        assertThrows(BadRequestException.class,
                () -> direccionService.eliminarDireccion(99L, usuario.getEmail()));

        assertTrue(direccionAjena.isActiva());
        assertTrue(direccionAjena.isEsPrincipal());
        verify(direccionRepository, never()).findFirstByUsuarioIdAndActivaTrueAndIdNotOrderByIdDesc(any(), any());
        verify(direccionRepository, never()).deleteById(any());
    }

    @Test
    void eliminarDireccion_CuandoDireccionNoExiste_DebeLanzarResourceNotFoundException() {
        when(usuarioRepository.findByEmail(usuario.getEmail())).thenReturn(Optional.of(usuario));
        when(direccionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> direccionService.eliminarDireccion(999L, usuario.getEmail()));

        verify(direccionRepository, never()).deleteById(any());
    }
}

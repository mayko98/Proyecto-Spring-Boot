package com.example.App.service;

import com.example.App.dto.usuario.PasswordChangeRequestDto;
import com.example.App.dto.usuario.PerfilUpdateRequestDto;
import com.example.App.dto.usuario.UsuarioResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.exception.ResourceNotFoundException;
import com.example.App.model.EstadoPedido;
import com.example.App.model.Tipo;
import com.example.App.model.Usuario;
import com.example.App.repository.UsuarioRepository;
import com.example.App.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PedidoRepository pedidoRepository;

    private final PasswordEncoder passwordEncoder;
    @Transactional(readOnly = true)
    public UsuarioResponseDto getPerfil(String email) {
        return UsuarioResponseDto.fromEntity(buscarPorEmail(email));
    }

    @Transactional
    public UsuarioResponseDto updatePerfil(String email, PerfilUpdateRequestDto dto) {
        Usuario usuario = buscarPorEmail(email);

        usuario.setNombre(dto.nombre().trim());
        usuario.setApellido(dto.apellido().trim());
        usuario.setFechaNacimiento(dto.fechaNacimiento());

        return UsuarioResponseDto.fromEntity(usuarioRepository.save(usuario));
    }

    @Transactional
    public void cambiarPassword(String email, PasswordChangeRequestDto dto) {
        Usuario usuario = buscarPorEmail(email);

        if (!passwordEncoder.matches(dto.passwordActual(), usuario.getPassword())) {
            throw new BadRequestException("La contraseña actual es incorrecta");
        }

        if (passwordEncoder.matches(dto.passwordNueva(), usuario.getPassword())) {
            throw new BadRequestException("La nueva contraseña debe ser distinta a la actual");
        }

        usuario.setPassword(passwordEncoder.encode(dto.passwordNueva()));
        usuarioRepository.save(usuario);
    }



    private Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el email: " + email));
    }

    @Transactional
    public void eliminarCuenta(String email) {
        Usuario usuario = buscarPorEmail(email);
        comprobarcuenta(usuario);
            usuario.setActivo(false);
            usuario.setFechaBaja(java.time.LocalDateTime.now());
            usuarioRepository.save(usuario);

    }
    @Transactional
    public void eliminarCuentaPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con el id: " + id));
        comprobarcuenta(usuario);

        usuario.setActivo(false);
        usuario.setFechaBaja(java.time.LocalDateTime.now());
        usuarioRepository.save(usuario);
    }


    private void comprobarcuenta(Usuario usuario) {
        if (!usuario.isActivo()) {
            throw new BadRequestException("La cuenta del usuario ya está desactivada");
        }

        if (pedidoRepository.algunpedidosegunestados(usuario.getId(), Arrays.asList(EstadoPedido.PENDIENTE, EstadoPedido.PAGADO, EstadoPedido.ENVIADO))) {
            throw new BadRequestException("El usuario tiene pedidos pendientes, pagados o enviados y no puede ser eliminado");
        }
        if ( usuario.getTipo() == Tipo.ADMIN && usuarioRepository.totaladmin() <= 1 ) {
            throw new BadRequestException("No se puede eliminar la cuenta del último administrador");
        }
    }
}

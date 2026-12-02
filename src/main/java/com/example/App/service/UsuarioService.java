package com.example.App.service;

import com.example.App.dto.usuario.PasswordChangeRequestDto;
import com.example.App.dto.usuario.PerfilUpdateRequestDto;
import com.example.App.dto.usuario.UsuarioResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.exception.ResourceNotFoundException;
import com.example.App.model.Usuario;
import com.example.App.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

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

}

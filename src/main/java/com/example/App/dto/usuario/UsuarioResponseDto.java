package com.example.App.dto.usuario;

import com.example.App.model.Usuario;

import java.time.LocalDate;

public record UsuarioResponseDto(
        Long id,
        String nombre,
        String apellido,
        String email,
        String rol,
        LocalDate fechaNacimiento
) {
    public static UsuarioResponseDto fromEntity(Usuario usuario) {
        return new UsuarioResponseDto(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getApellido(),
                usuario.getEmail(),
                usuario.getTipo().name(),
                usuario.getFechaNacimiento()
        );
    }
}

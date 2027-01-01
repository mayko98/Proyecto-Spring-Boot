package com.example.App.controller;

import com.example.App.dto.usuario.PasswordChangeRequestDto;
import com.example.App.dto.usuario.PerfilUpdateRequestDto;
import com.example.App.dto.usuario.UsuarioResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.service.UsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponseDto> getPerfil(Authentication authentication) {
        return ResponseEntity.ok(usuarioService.getPerfil(obtenerEmail(authentication)));
    }

    @PutMapping("/me")
    public ResponseEntity<UsuarioResponseDto> updatePerfil(
            @Valid @RequestBody PerfilUpdateRequestDto dto,
            Authentication authentication
    ) {
        return ResponseEntity.ok(usuarioService.updatePerfil(obtenerEmail(authentication), dto));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> cambiarPassword(
            @Valid @RequestBody PasswordChangeRequestDto dto,
            Authentication authentication
    ) {
        usuarioService.cambiarPassword(obtenerEmail(authentication), dto);
        return ResponseEntity.noContent().build();
    }

    private String obtenerEmail(Authentication authentication) {
        if (authentication == null) {
            throw new BadRequestException("Usuario no autenticado");
        }
        return authentication.getName();
    }


    @DeleteMapping("/me") // Endpoint para eliminar la cuenta del usuario autenticado
    public ResponseEntity<Void> eliminarCuenta(Authentication authentication) {
        String email = obtenerEmail(authentication);
        usuarioService.eliminarCuenta(email);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")// Endpoint para eliminar la cuenta de un usuario por su ID (solo para administradores)
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> eliminarCuentaPorId(@PathVariable Long id) {
        usuarioService.eliminarCuentaPorId(id);
        return ResponseEntity.noContent().build();
    }
}

package com.example.App.controller;

import com.example.App.dto.direccion.DireccionRequestDto;
import com.example.App.dto.direccion.DireccionResponseDto;
import com.example.App.exception.BadRequestException;
import com.example.App.service.DireccionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@Validated
@RequestMapping("/api/v1/direcciones")
public class DireccionController {

    private final DireccionService direccionService;


    @GetMapping("")
    public ResponseEntity<List<DireccionResponseDto>> findAllDirecciones(
            Authentication authentication
    ) {
        return new ResponseEntity<>(direccionService.getDirecciones(obtenerEmail(authentication)), HttpStatus.OK);

    }

    @PostMapping("")
    public ResponseEntity<DireccionResponseDto> saveDireccion(
            @Valid @RequestBody DireccionRequestDto dto,
            Authentication authentication
            ){

        return new ResponseEntity<>(direccionService.save(dto,obtenerEmail(authentication)), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}/principal")
    public ResponseEntity<DireccionResponseDto> marcarPrincipal(
            @PathVariable @Positive(message = "El ID de la dirección debe ser positivo") Long id,
            Authentication authentication) {
        return new ResponseEntity<>(direccionService.marcarPrincipal(id,obtenerEmail(authentication)), HttpStatus.OK);
    }



    private String obtenerEmail(Authentication authentication) {
        if (authentication == null) {
            throw new BadRequestException("Usuario no autenticado");
        }
        return authentication.getName();
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDireccion(
            @Positive(message = "EL indentificador debe ser un numero positivo mayor a 0")
            @PathVariable("id") Long id,
            Authentication authentication
    ){
        direccionService.eliminarDireccion(id,obtenerEmail(authentication));
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}

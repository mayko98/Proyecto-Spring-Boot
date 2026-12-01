package com.example.App.dto.direccion;

import com.example.App.model.Direccion;

public record DireccionResponseDto(
        Long id,
        String alias,
        String calle,
        String ciudad,
        String provincia,
        String codigoPostal,
        String pais,
        boolean esPrincipal
) {
    public static DireccionResponseDto fromEntity(Direccion direccion) {
        return new DireccionResponseDto(
                direccion.getId(),
                direccion.getAlias(),
                direccion.getCalle(),
                direccion.getCiudad(),
                direccion.getProvincia(),
                direccion.getCodigoPostal(),
                direccion.getPais(),
                direccion.isEsPrincipal()
        );
    }
}
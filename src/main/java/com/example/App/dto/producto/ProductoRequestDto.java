package com.example.App.dto.producto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.Set;

public record ProductoRequestDto(
        @NotBlank(message = "El nombre no puede estar vacío")
        @Size(min = 3, max = 100, message = "El nombre debe tener entre 3 y 100 caracteres")
        String nombre,

        @Size(max = 2000, message = "La descripción no puede superar los 2000 caracteres")
        @NotBlank(message = "La descripción es obligatoria")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser estrictamente mayor que cero")
        BigDecimal precio,

        @PositiveOrZero(message = "El stock no puede ser negativo")
        Integer stock,

        @Size(max = 50, message = "El código no puede superar los 50 caracteres")
        String codigoReferencia,

        @Size(max = 500, message = "La URL de la imagen no puede superar los 500 caracteres")
        String imagenUrl,

        @NotEmpty(message = "El producto debe pertenecer al menos a una categoría")
        Set<@Positive(message = "EL id de cada categoria debe ser mayor a 0") Long> categoriasIds
) {
    public ProductoRequestDto {
        if (stock == null) {
            stock = 0;
        }
    }

    public ProductoRequestDto(String nombre, String descripcion, BigDecimal precio, Integer stock, String codigoReferencia, Set<Long> categoriasIds) {
        this(nombre, descripcion, precio, stock, codigoReferencia, null, categoriasIds);
    }
}

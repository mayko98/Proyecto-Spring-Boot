package com.example.App.dto.direccion;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DireccionRequestDto(
        @Size(max = 30, message = "El alias no puede superar los 30 caracteres")
        String alias,

        @NotBlank(message = "La calle es obligatoria")
        @Size(min = 3, max = 150, message = "La calle debe tener entre 3 y 150 caracteres")
        String calle,

        @NotBlank(message = "La ciudad es obligatoria")
        @Size(min = 2, max = 50, message = "La ciudad debe tener entre 2 y 50 caracteres")
        String ciudad,

        @NotBlank(message = "La provincia es obligatoria")
        @Size(min = 2, max = 50, message = "La provincia debe tener entre 2 y 50 caracteres")
        String provincia,

        @NotBlank(message = "El código postal es obligatorio")
        @Size(min = 4, max = 10, message = "El código postal debe tener entre 4 y 10 caracteres")
        String codigoPostal,

        @NotBlank(message = "El país es obligatorio")
        @Size(min = 2, max = 50, message = "El país debe tener entre 2 y 50 caracteres")
        String pais

) {
}

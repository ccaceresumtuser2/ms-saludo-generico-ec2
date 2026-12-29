package com.saludo.mssaludo.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

/**
 * Filtros opcionales para listar carros (parámetros de consulta de GET /api/carros).
 * Los campos vacíos no filtran. Los textos buscan coincidencias parciales sin
 * distinguir mayúsculas; los rangos incluyen sus extremos.
 */
public record CarroFiltro(
        @Schema(description = "Marca (parcial)", example = "toyota") String marca,
        @Schema(description = "Modelo (parcial)", example = "corolla") String modelo,
        @Schema(description = "Color (parcial)", example = "blanco") String color,
        @Schema(description = "Año mínimo", example = "2021") Integer anioMin,
        @Schema(description = "Año máximo", example = "2024") Integer anioMax,
        @Schema(description = "Precio mínimo", example = "50000000") BigDecimal precioMin,
        @Schema(description = "Precio máximo", example = "100000000") BigDecimal precioMax,
        @Schema(description = "Kilometraje máximo", example = "50000") Integer kilometrajeMax
) {

    public static CarroFiltro vacio() {
        return new CarroFiltro(null, null, null, null, null, null, null, null);
    }
}

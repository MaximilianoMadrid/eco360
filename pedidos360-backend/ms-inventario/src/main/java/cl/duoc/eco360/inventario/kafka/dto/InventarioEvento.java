package cl.duoc.eco360.inventario.kafka.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record InventarioEvento(

    @NotBlank
    String eventoId,

    @NotBlank
    String tipoEvento,

    @NotNull
    @Positive
    Long productoId,

    @NotBlank
    String producto,

    @NotNull
    @PositiveOrZero
    Integer stock,

    @NotBlank
    String unidad,

    @NotBlank
    String fechaEvento

) {
}

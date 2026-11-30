package cl.duoc.eco360.inventario.kafka.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoEvento(

    @NotBlank
    String eventoId,

    @NotBlank
    String tipoEvento,

    @NotNull
    @Positive
    Long pedidoId,

    @NotBlank
    String producto,

    @NotNull
    @Positive
    Integer cantidad,

    @NotBlank
    String estado,

    @NotBlank
    String fechaEvento

) {
}
package cl.duoc.eco360.kafkaadmin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ActualizarParticionesRequest(

    @NotNull
    @Min(1)
    @Max(12)
    Integer particiones

) {
}
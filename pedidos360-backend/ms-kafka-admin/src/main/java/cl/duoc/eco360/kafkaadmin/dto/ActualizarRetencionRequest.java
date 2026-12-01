package cl.duoc.eco360.kafkaadmin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ActualizarRetencionRequest(

    @NotNull
    @Min(60000)
    Long retentionMs

) {
}
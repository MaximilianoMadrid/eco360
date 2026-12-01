package cl.duoc.eco360.kafkaadmin.dto;

import jakarta.validation.constraints.*;

public record CrearTopicRequest(

    @NotBlank
    @Pattern(regexp = "[a-zA-Z0-9][a-zA-Z0-9._-]{0,248}")
    String nombre,

    @NotNull
    @Min(1)
    @Max(12)
    Integer particiones,

    @NotNull
    @Min(1)
    @Max(2)
    Integer replicas,

    @NotNull
    @Min(60000)
    Long retentionMs,

    @NotBlank
    @Pattern(regexp = "delete|compact")
    String cleanupPolicy

) {
}
package cl.duoc.eco360.kafkaadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ActualizarCleanupRequest(

    @NotBlank
    @Pattern(regexp = "delete|compact")
    String cleanupPolicy

) {
}
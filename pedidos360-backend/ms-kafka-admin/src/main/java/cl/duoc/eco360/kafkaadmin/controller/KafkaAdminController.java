package cl.duoc.eco360.kafkaadmin.controller;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import cl.duoc.eco360.kafkaadmin.dto.*;
import cl.duoc.eco360.kafkaadmin.service.KafkaAdminService;

@RestController
@RequestMapping("/api/kafka")
public class KafkaAdminController {

    private final KafkaAdminService service;

    public KafkaAdminController(
            KafkaAdminService service) {

        this.service = service;
    }

    // ==========================================
    // TOPICOS
    // ==========================================

    @GetMapping("/topics")
    public List<String> listarTopics() {

        return service.listarTopics();
    }

    @GetMapping("/topics/{nombre}")
    public Map<String, Object> obtenerTopic(
            @PathVariable String nombre) {

        return service.obtenerTopic(nombre);
    }

    @PostMapping("/topics")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> crearTopic(
            @Valid @RequestBody CrearTopicRequest request) {

        return service.crearTopic(request);
    }

    @PatchMapping("/topics/{nombre}/retention")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void actualizarRetencion(

            @PathVariable String nombre,

            @Valid @RequestBody
            ActualizarRetencionRequest request) {

        service.actualizarRetencion(
            nombre,
            request.retentionMs()
        );
    }

    @PatchMapping("/topics/{nombre}/cleanup")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void actualizarCleanup(

            @PathVariable String nombre,

            @Valid @RequestBody
            ActualizarCleanupRequest request) {

        service.actualizarCleanup(
            nombre,
            request.cleanupPolicy()
        );
    }

    @PatchMapping("/topics/{nombre}/partitions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void actualizarParticiones(

            @PathVariable String nombre,

            @Valid @RequestBody
            ActualizarParticionesRequest request) {

        service.actualizarParticiones(
            nombre,
            request.particiones()
        );
    }

    @DeleteMapping("/topics/{nombre}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarTopic(
            @PathVariable String nombre) {

        service.eliminarTopic(nombre);
    }

    // ==========================================
    // CONSUMER GROUPS
    // ==========================================

    @GetMapping("/groups")
    public List<String> listarGroups() {

        return service.listarGroups();
    }

    @GetMapping("/groups/{id}")
    public Map<String, Object> obtenerGroup(
            @PathVariable String id) {

        return service.obtenerGroup(id);
    }

    @GetMapping("/groups/{id}/offsets")
    public Map<String, Object> obtenerOffsets(
            @PathVariable String id) {

        return service.obtenerOffsets(id);
    }
}
package cl.duoc.eco360.kafkaadmin.service;

import java.util.*;
import java.util.concurrent.*;

import org.apache.kafka.clients.admin.*;
import org.apache.kafka.clients.consumer.OffsetAndMetadata;
import org.apache.kafka.common.KafkaFuture;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.config.ConfigResource;
import org.apache.kafka.common.errors.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import cl.duoc.eco360.kafkaadmin.dto.CrearTopicRequest;

@Service
public class KafkaAdminService {

    private static final Logger log =
        LoggerFactory.getLogger(KafkaAdminService.class);

    private final AdminClient adminClient;
    private final String allowedPrefix;

    public KafkaAdminService(
            AdminClient adminClient,

            @Value("${eco360.kafka.admin.allowed-prefix}")
            String allowedPrefix) {

        this.adminClient = adminClient;
        this.allowedPrefix = allowedPrefix;
    }

    // ==========================================
    // LISTAR TOPICOS
    // ==========================================

    public List<String> listarTopics() {

        Set<String> nombres = esperar(
            adminClient.listTopics().names()
        );

        return nombres.stream()
            .sorted()
            .toList();
    }

    // ==========================================
    // CONSULTAR TOPICO
    // ==========================================

    public Map<String, Object> obtenerTopic(String nombre) {

        TopicDescription descripcion = esperar(
            adminClient.describeTopics(
                List.of(nombre)
            ).allTopicNames()
        ).get(nombre);

        ConfigResource recurso = new ConfigResource(
            ConfigResource.Type.TOPIC,
            nombre
        );

        Config configuracion = esperar(
            adminClient.describeConfigs(
                List.of(recurso)
            ).all()
        ).get(recurso);

        List<Map<String, Object>> particiones =
            new ArrayList<>();

        for (var particion : descripcion.partitions()) {

            Map<String, Object> detalle =
                new LinkedHashMap<>();

            detalle.put(
                "particion",
                particion.partition()
            );

            detalle.put(
                "leader",
                particion.leader() == null
                    ? null
                    : particion.leader().id()
            );

            detalle.put(
                "replicas",
                particion.replicas().stream()
                    .map(nodo -> nodo.id())
                    .toList()
            );

            detalle.put(
                "isr",
                particion.isr().stream()
                    .map(nodo -> nodo.id())
                    .toList()
            );

            particiones.add(detalle);
        }

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("nombre", nombre);

        respuesta.put(
            "particiones",
            descripcion.partitions().size()
        );

        respuesta.put(
            "replicationFactor",
            descripcion.partitions().get(0)
                .replicas().size()
        );

        respuesta.put(
            "retentionMs",
            valorConfig(configuracion, "retention.ms")
        );

        respuesta.put(
            "retentionBytes",
            valorConfig(configuracion, "retention.bytes")
        );

        respuesta.put(
            "cleanupPolicy",
            valorConfig(configuracion, "cleanup.policy")
        );

        respuesta.put("detalleParticiones", particiones);

        return respuesta;
    }

    private String valorConfig(
            Config config,
            String nombre) {

        ConfigEntry entrada = config.get(nombre);

        return entrada == null
            ? null
            : entrada.value();
    }

    // ==========================================
    // CREAR TOPICO
    // ==========================================

    public Map<String, Object> crearTopic(
            CrearTopicRequest request) {

        validarTopicLaboratorio(request.nombre());

        int brokers = esperar(
            adminClient.describeCluster().nodes()
        ).size();

        if (request.replicas() > brokers) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No existen suficientes brokers"
            );
        }

        NewTopic topic = new NewTopic(
            request.nombre(),
            request.particiones(),
            request.replicas().shortValue()
        );

        topic.configs(
            Map.of(
                "retention.ms",
                request.retentionMs().toString(),

                "cleanup.policy",
                request.cleanupPolicy()
            )
        );

        esperar(
            adminClient.createTopics(
                List.of(topic)
            ).all()
        );

        log.info(
            "[KAFKA-ADMIN] Topic creado nombre={} particiones={} replicas={}",
            request.nombre(),
            request.particiones(),
            request.replicas()
        );

        return Map.of(
            "mensaje", "Topic creado correctamente",
            "nombre", request.nombre()
        );
    }

    // ==========================================
    // MODIFICAR RETENCION
    // ==========================================

    public void actualizarRetencion(
            String nombre,
            Long retentionMs) {

        validarTopicLaboratorio(nombre);

        modificarConfiguracion(
            nombre,
            "retention.ms",
            retentionMs.toString()
        );
    }

    // ==========================================
    // MODIFICAR CLEANUP POLICY
    // ==========================================

    public void actualizarCleanup(
            String nombre,
            String cleanupPolicy) {

        validarTopicLaboratorio(nombre);

        modificarConfiguracion(
            nombre,
            "cleanup.policy",
            cleanupPolicy
        );
    }

    private void modificarConfiguracion(
            String nombre,
            String propiedad,
            String valor) {

        ConfigResource recurso = new ConfigResource(
            ConfigResource.Type.TOPIC,
            nombre
        );

        AlterConfigOp operacion = new AlterConfigOp(

            new ConfigEntry(propiedad, valor),

            AlterConfigOp.OpType.SET
        );

        esperar(
            adminClient.incrementalAlterConfigs(
                Map.of(recurso, List.of(operacion))
            ).all()
        );

        log.info(
            "[KAFKA-ADMIN] Configuracion modificada topic={} propiedad={} valor={}",
            nombre,
            propiedad,
            valor
        );
    }

    // ==========================================
    // AUMENTAR PARTICIONES
    // ==========================================

    public void actualizarParticiones(
            String nombre,
            Integer cantidad) {

        validarTopicLaboratorio(nombre);

        TopicDescription descripcion = esperar(
            adminClient.describeTopics(
                List.of(nombre)
            ).allTopicNames()
        ).get(nombre);

        int actuales = descripcion.partitions().size();

        if (cantidad <= actuales) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "La nueva cantidad debe ser mayor a "
                    + actuales
            );
        }

        esperar(
            adminClient.createPartitions(
                Map.of(
                    nombre,
                    NewPartitions.increaseTo(cantidad)
                )
            ).all()
        );

        log.info(
            "[KAFKA-ADMIN] Particiones modificadas topic={} anteriores={} nuevas={}",
            nombre,
            actuales,
            cantidad
        );
    }

    // ==========================================
    // ELIMINAR TOPICO
    // ==========================================

    public void eliminarTopic(String nombre) {

        validarTopicLaboratorio(nombre);

        esperar(
            adminClient.deleteTopics(
                List.of(nombre)
            ).all()
        );

        log.info(
            "[KAFKA-ADMIN] Topic eliminado nombre={}",
            nombre
        );
    }

    // ==========================================
    // LISTAR CONSUMER GROUPS
    // ==========================================

    public List<String> listarGroups() {

        return esperar(
            adminClient.listConsumerGroups().all()
        ).stream()

            .map(ConsumerGroupListing::groupId)

            .sorted()

            .toList();
    }

    // ==========================================
    // CONSULTAR CONSUMER GROUP
    // ==========================================

    public Map<String, Object> obtenerGroup(String id) {

        ConsumerGroupDescription grupo = esperar(
            adminClient.describeConsumerGroups(
                List.of(id)
            ).all()
        ).get(id);

        List<Map<String, Object>> miembros =
            new ArrayList<>();

        for (MemberDescription miembro : grupo.members()) {

            Map<String, Object> detalle =
                new LinkedHashMap<>();

            detalle.put(
                "consumerId",
                miembro.consumerId()
            );

            detalle.put(
                "clientId",
                miembro.clientId()
            );

            detalle.put(
                "host",
                miembro.host()
            );

            detalle.put(
                "particiones",
                miembro.assignment()
                    .topicPartitions()
                    .stream()
                    .map(TopicPartition::toString)
                    .sorted()
                    .toList()
            );

            miembros.add(detalle);
        }

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("groupId", id);

        respuesta.put(
            "estado",
            grupo.state().toString()
        );

        respuesta.put(
            "cantidadMiembros",
            grupo.members().size()
        );

        respuesta.put(
            "coordinador",
            grupo.coordinator().id()
        );

        respuesta.put("miembros", miembros);

        return respuesta;
    }

    // ==========================================
    // CONSULTAR OFFSETS Y LAG
    // ==========================================

    public Map<String, Object> obtenerOffsets(
            String groupId) {

        ConsumerGroupDescription grupo = esperar(
            adminClient.describeConsumerGroups(
                List.of(groupId)
            ).all()
        ).get(groupId);

        Map<TopicPartition, OffsetAndMetadata> offsets =
            esperar(
                adminClient.listConsumerGroupOffsets(
                    groupId
                ).partitionsToOffsetAndMetadata()
            );

        Set<TopicPartition> particiones =
            new HashSet<>(offsets.keySet());

        // Incluir particiones activas sin offset confirmado
        for (MemberDescription miembro : grupo.members()) {

            particiones.addAll(
                miembro.assignment().topicPartitions()
            );
        }

        Map<TopicPartition, OffsetSpec> consulta =
            new HashMap<>();

        for (TopicPartition particion : particiones) {

            consulta.put(
                particion,
                OffsetSpec.latest()
            );
        }

        Map<TopicPartition, ListOffsetsResult.ListOffsetsResultInfo>
            ultimosOffsets = consulta.isEmpty()

                ? Collections.emptyMap()

                : esperar(
                    adminClient.listOffsets(consulta).all()
                );

        List<Map<String, Object>> resultado =
            new ArrayList<>();

        long lagTotal = 0;
        boolean lagCompleto = true;

        List<TopicPartition> ordenadas =
            particiones.stream()

                .sorted(
                    Comparator
                        .comparing(TopicPartition::topic)
                        .thenComparingInt(
                            TopicPartition::partition
                        )
                )

                .toList();

        for (TopicPartition particion : ordenadas) {

            OffsetAndMetadata confirmado =
                offsets.get(particion);

            long ultimo =
                ultimosOffsets.get(particion).offset();

            Long actual = confirmado == null

                ? null

                : confirmado.offset();

            Long lag = actual == null

                ? null

                : Math.max(0L, ultimo - actual);

            if (lag == null) {

                lagCompleto = false;

            } else {

                lagTotal += lag;
            }

            Map<String, Object> detalle =
                new LinkedHashMap<>();

            detalle.put(
                "topic",
                particion.topic()
            );

            detalle.put(
                "particion",
                particion.partition()
            );

            detalle.put("currentOffset", actual);
            detalle.put("logEndOffset", ultimo);
            detalle.put("lag", lag);

            resultado.add(detalle);
        }

        Map<String, Object> respuesta =
            new LinkedHashMap<>();

        respuesta.put("groupId", groupId);

        respuesta.put(
            "lagTotal",
            lagCompleto ? lagTotal : null
        );

        respuesta.put("lagCompleto", lagCompleto);

        respuesta.put("particiones", resultado);

        return respuesta;
    }

    // ==========================================
    // PROTEGER TOPICOS PRINCIPALES
    // ==========================================

    private void validarTopicLaboratorio(String nombre) {

        if (nombre == null
                || !nombre.startsWith(allowedPrefix)
                || nombre.length() <= allowedPrefix.length()
                || nombre.length() > 249
                || !nombre.matches("[a-zA-Z0-9._-]+")) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,

                "Solo se permiten operaciones sobre topics "
                + "con prefijo " + allowedPrefix
            );
        }
    }

    // ==========================================
    // MANEJO CENTRALIZADO DE ERRORES
    // ==========================================

    private <T> T esperar(KafkaFuture<T> future) {

        try {

            return future.get(12, TimeUnit.SECONDS);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Operacion interrumpida",
                e
            );

        } catch (java.util.concurrent.TimeoutException e) {

            throw new ResponseStatusException(
                HttpStatus.GATEWAY_TIMEOUT,
                "Tiempo de espera agotado",
                e
            );

        } catch (ExecutionException e) {

            Throwable causa = e.getCause();

            if (causa instanceof TopicExistsException) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El topic ya existe",
                    causa
                );
            }

            if (causa instanceof UnknownTopicOrPartitionException
                    || causa instanceof GroupIdNotFoundException) {

                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Topic o grupo no encontrado",
                    causa
                );
            }

            if (causa instanceof InvalidTopicException
                    || causa instanceof InvalidPartitionsException
                    || causa instanceof InvalidReplicationFactorException
                    || causa instanceof InvalidConfigurationException
                    || causa instanceof InvalidRequestException) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Configuracion Kafka invalida",
                    causa
                );
            }

            if (causa instanceof
                    org.apache.kafka.common.errors.TimeoutException) {

                throw new ResponseStatusException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "Kafka no respondio a tiempo",
                    causa
                );
            }

            log.error(
                "[KAFKA-ADMIN] Error administrativo",
                causa
            );

            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Error de comunicacion con Kafka",
                causa
            );
        }
    }
}
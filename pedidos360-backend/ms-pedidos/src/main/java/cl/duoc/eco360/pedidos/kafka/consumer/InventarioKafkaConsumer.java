package cl.duoc.eco360.pedidos.kafka.consumer;

import java.util.Set;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.beans.factory.annotation.Value;

import tools.jackson.databind.json.JsonMapper;

import cl.duoc.eco360.pedidos.kafka.dto.InventarioEvento;

@Component
public class InventarioKafkaConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(InventarioKafkaConsumer.class);

    private final JsonMapper jsonMapper;
    private final Validator validator;

    public InventarioKafkaConsumer(Validator validator) {

        this.jsonMapper = JsonMapper.builder().build();
        this.validator = validator;
    }

    @Value("${eco360.kafka.test.failures-enabled:false}")
        private boolean pruebasErroresHabilitadas;

    @KafkaListener(
        topics = "${eco360.kafka.topics.inventario}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumir(ConsumerRecord<String, String> record) {

        log.info(
            "[KAFKA-CONSUMER] Recibiendo inventario topic={} key={} partition={} offset={}",
            record.topic(),
            record.key(),
            record.partition(),
            record.offset()
        );

        // 1. Deserializar JSON
        InventarioEvento evento = jsonMapper.readValue(
            record.value(),
            InventarioEvento.class
        );

        // 2. Validar DTO
        validar(evento);

        // Simulacion controlada de error de procesamiento
        if (pruebasErroresHabilitadas && "FALLO_KAFKA_TEST".equals(evento.producto())) {
                throw new IllegalStateException( "Fallo temporal simulado en consumidor de inventario" );
        }

        // 3. Procesar segun el tipo de evento
        switch (evento.tipoEvento()) {

            case "PRODUCTO_CREADO" -> log.info(
                "[KAFKA-CONSUMER] Nuevo producto ID={} nombre={} stock={} {}",
                evento.productoId(),
                evento.producto(),
                evento.stock(),
                evento.unidad()
            );

            case "PRODUCTO_ACTUALIZADO" -> log.info(
                "[KAFKA-CONSUMER] Producto actualizado ID={} stock={} {}",
                evento.productoId(),
                evento.stock(),
                evento.unidad()
            );

            case "PRODUCTO_ELIMINADO" -> log.info(
                "[KAFKA-CONSUMER] Producto eliminado ID={} nombre={}",
                evento.productoId(),
                evento.producto()
            );

            case "STOCK_RESERVADO" -> log.info(
                "[KAFKA-CONSUMER] Stock reservado producto={} disponible={} {}",
                evento.producto(),
                evento.stock(),
                evento.unidad()
            );

            case "STOCK_LIBERADO" -> log.info(
                "[KAFKA-CONSUMER] Stock liberado producto={} disponible={} {}",
                evento.producto(),
                evento.stock(),
                evento.unidad()
            );

            default -> throw new IllegalArgumentException(
                "Tipo de evento de inventario desconocido: "
                + evento.tipoEvento()
            );
        }

        // 4. Confirmar procesamiento en logs
        log.info(
            "[KAFKA-CONSUMER] PROCESADO eventoId={} tipo={} partition={} offset={}",
            evento.eventoId(),
            evento.tipoEvento(),
            record.partition(),
            record.offset()
        );
    }

    private void validar(InventarioEvento evento) {

        if (evento == null) {
            throw new IllegalArgumentException(
                "El evento de inventario no puede ser nulo"
            );
        }

        Set<ConstraintViolation<InventarioEvento>> errores =
                validator.validate(evento);

        if (!errores.isEmpty()) {

            throw new IllegalArgumentException(
                "Evento de inventario invalido: " + errores
            );
        }
    }
}
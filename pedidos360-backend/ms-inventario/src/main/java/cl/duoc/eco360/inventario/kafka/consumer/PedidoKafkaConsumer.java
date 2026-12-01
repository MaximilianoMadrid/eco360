package cl.duoc.eco360.inventario.kafka.consumer;

import java.util.Set;

import org.apache.kafka.clients.consumer.ConsumerRecord;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import tools.jackson.databind.json.JsonMapper;

import cl.duoc.eco360.inventario.kafka.dto.PedidoEvento;

@Component
public class PedidoKafkaConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(PedidoKafkaConsumer.class);

    private final JsonMapper jsonMapper;
    private final Validator validator;

    public PedidoKafkaConsumer(Validator validator) {

        this.jsonMapper = JsonMapper.builder().build();
        this.validator = validator;
    }

    @Value("${eco360.kafka.test.failures-enabled:false}")
    private boolean pruebasErroresHabilitadas;

    @KafkaListener(
        topics = "${eco360.kafka.topics.pedidos}",
        groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumir(ConsumerRecord<String, String> record) {

        log.info(
            "[KAFKA-CONSUMER] Recibiendo pedido topic={} key={} partition={} offset={}",
            record.topic(),
            record.key(),
            record.partition(),
            record.offset()
        );

        // 1. Deserializar JSON
        PedidoEvento evento = jsonMapper.readValue(
            record.value(),
            PedidoEvento.class
        );

        // 2. Validar DTO
        validar(evento);

        // Simulacion controlada de error de procesamiento
        if (pruebasErroresHabilitadas && "FALLO_KAFKA_TEST".equals(evento.producto())) {
            throw new IllegalStateException("Fallo temporal simulado en consumidor de pedidos");
        }

        // 3. Procesar segun el tipo de evento
        switch (evento.tipoEvento()) {

            case "PEDIDO_CREADO" -> log.info(
                "[KAFKA-CONSUMER] Nuevo pedido ID={} producto={} cantidad={}",
                evento.pedidoId(),
                evento.producto(),
                evento.cantidad()
            );

            case "PEDIDO_ESTADO_ACTUALIZADO" -> log.info(
                "[KAFKA-CONSUMER] Pedido ID={} nuevo estado={}",
                evento.pedidoId(),
                evento.estado()
            );

            case "PEDIDO_CANCELADO" -> log.info(
                "[KAFKA-CONSUMER] Pedido cancelado ID={} producto={}",
                evento.pedidoId(),
                evento.producto()
            );

            case "PEDIDO_ELIMINADO" -> log.info(
                "[KAFKA-CONSUMER] Pedido eliminado ID={}",
                evento.pedidoId()
            );

            default -> throw new IllegalArgumentException(
                "Tipo de evento de pedido desconocido: "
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

    private void validar(PedidoEvento evento) {

        if (evento == null) {
            throw new IllegalArgumentException(
                "El evento de pedido no puede ser nulo"
            );
        }

        Set<ConstraintViolation<PedidoEvento>> errores =
                validator.validate(evento);

        if (!errores.isEmpty()) {

            throw new IllegalArgumentException(
                "Evento de pedido invalido: " + errores
            );
        }
    }
}
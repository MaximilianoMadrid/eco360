package cl.duoc.eco360.inventario.kafka.producer;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import cl.duoc.eco360.inventario.kafka.dto.InventarioEvento;
import cl.duoc.eco360.inventario.model.Producto;

@Component
public class InventarioKafkaProducer {

    private static final Logger log =
            LoggerFactory.getLogger(InventarioKafkaProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public InventarioKafkaProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${eco360.kafka.topics.inventario}") String topic) {

        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publicar(String tipoEvento, Producto producto) {

        InventarioEvento evento = new InventarioEvento(
                UUID.randomUUID().toString(),
                tipoEvento,
                producto.getId(),
                producto.getProducto(),
                producto.getStock(),
                producto.getUnidad(),
                Instant.now().toString()
        );

        if (TransactionSynchronizationManager.isActualTransactionActive()
                && TransactionSynchronizationManager.isSynchronizationActive()) {

            TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCommit() {
                        enviar(evento);
                    }
                }
            );

        } else {
            enviar(evento);
        }
    }

    private void enviar(InventarioEvento evento) {

        String key = evento.productoId().toString();

        try {

            kafkaTemplate.send(topic, key, evento)
                    .whenComplete((resultado, error) -> {

                if (error != null) {

                    log.error(
                        "[KAFKA-PRODUCER] Error publicando productoId={} eventoId={}",
                        evento.productoId(),
                        evento.eventoId(),
                        error
                    );

                } else {

                    log.info(
                        "[KAFKA-PRODUCER] Evento={} productoId={} topic={} partition={} offset={}",
                        evento.tipoEvento(),
                        evento.productoId(),
                        resultado.getRecordMetadata().topic(),
                        resultado.getRecordMetadata().partition(),
                        resultado.getRecordMetadata().offset()
                    );
                }
            });

        } catch (RuntimeException e) {

            log.error(
                "[KAFKA-PRODUCER] No se pudo enviar productoId={}",
                evento.productoId(),
                e
            );
        }
    }
}
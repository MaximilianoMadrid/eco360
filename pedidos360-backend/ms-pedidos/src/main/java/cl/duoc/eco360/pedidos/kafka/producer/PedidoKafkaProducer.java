package cl.duoc.eco360.pedidos.kafka.producer;

import java.time.Instant;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import cl.duoc.eco360.pedidos.kafka.dto.PedidoEvento;
import cl.duoc.eco360.pedidos.model.Pedido;

@Component
public class PedidoKafkaProducer {

    private static final Logger log =
            LoggerFactory.getLogger(PedidoKafkaProducer.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final String topic;

    public PedidoKafkaProducer(
            KafkaTemplate<String, Object> kafkaTemplate,
            @Value("${eco360.kafka.topics.pedidos}") String topic) {

        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    public void publicar(String tipoEvento, Pedido pedido) {

        PedidoEvento evento = new PedidoEvento(
                UUID.randomUUID().toString(),
                tipoEvento,
                pedido.getId(),
                pedido.getProducto(),
                pedido.getCantidad(),
                pedido.getEstado().name(),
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

    private void enviar(PedidoEvento evento) {

        String key = evento.pedidoId().toString();

        try {

            kafkaTemplate.send(topic, key, evento)
                    .whenComplete((resultado, error) -> {

                if (error != null) {

                    log.error(
                        "[KAFKA-PRODUCER] Error publicando pedidoId={} eventoId={}",
                        evento.pedidoId(),
                        evento.eventoId(),
                        error
                    );

                } else {

                    log.info(
                        "[KAFKA-PRODUCER] Evento={} pedidoId={} topic={} partition={} offset={}",
                        evento.tipoEvento(),
                        evento.pedidoId(),
                        resultado.getRecordMetadata().topic(),
                        resultado.getRecordMetadata().partition(),
                        resultado.getRecordMetadata().offset()
                    );
                }
            });

        } catch (RuntimeException e) {

            log.error(
                "[KAFKA-PRODUCER] No se pudo enviar pedidoId={}",
                evento.pedidoId(),
                e
            );
        }
    }
}
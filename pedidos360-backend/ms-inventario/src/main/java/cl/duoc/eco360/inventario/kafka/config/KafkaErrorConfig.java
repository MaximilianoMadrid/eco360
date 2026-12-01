package cl.duoc.eco360.inventario.kafka.config;

import java.util.HashMap;
import java.util.Map;

import jakarta.annotation.PreDestroy;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringSerializer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.RetryListener;

import org.springframework.kafka.support.serializer.JacksonJsonSerializer;
import org.springframework.util.backoff.FixedBackOff;

import tools.jackson.core.JacksonException;

@Configuration
public class KafkaErrorConfig {

    private static final Logger log =
            LoggerFactory.getLogger(KafkaErrorConfig.class);

    private DefaultKafkaProducerFactory<String, String> dltFactory;

    private KafkaTemplate<String, String> dltTemplate;

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, Object> kafkaTemplate,

            @Value("${eco360.kafka.retry.interval-ms:1000}")
            long intervalo,

            @Value("${eco360.kafka.retry.max-attempts:2}")
            long reintentos) {

        // 1. Copiar configuracion del productor existente
        Map<String, Object> propiedades = new HashMap<>(
            kafkaTemplate.getProducerFactory()
                         .getConfigurationProperties()
        );

        // 2. Serializadores para conservar el mensaje original
        propiedades.put(
            ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG,
            StringSerializer.class
        );

        propiedades.put(
            ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG,
            StringSerializer.class
        );

        propiedades.remove(
            JacksonJsonSerializer.ADD_TYPE_INFO_HEADERS
        );

        // 3. Productor exclusivo para mensajes fallidos
        dltFactory =
            new DefaultKafkaProducerFactory<>(propiedades);

        dltTemplate = new KafkaTemplate<>(dltFactory);

        // 4. Determinar destino DLT
        DeadLetterPublishingRecoverer recoverer =
            new DeadLetterPublishingRecoverer(
                dltTemplate,
                (record, exception) -> new TopicPartition(
                    record.topic() + ".DLT",
                    record.partition()
                )
            );

        // No considerar recuperado un mensaje si falla
        // su publicacion en el DLT
        recoverer.setFailIfSendResultIsError(true);

        // 5. Configurar intervalo y cantidad de reintentos
        DefaultErrorHandler errorHandler =
            new DefaultErrorHandler(
                recoverer,
                new FixedBackOff(intervalo, reintentos)
            );

        // 6. Errores permanentes: no requieren reintentos
        errorHandler.addNotRetryableExceptions(
            IllegalArgumentException.class,
            JacksonException.class
        );

        // 7. Registrar intentos y recuperaciones
        errorHandler.setRetryListeners(
            new RetryListener() {

                @Override
                public void failedDelivery(
                        org.apache.kafka.clients.consumer.ConsumerRecord<?, ?> record,
                        Exception ex,
                        int deliveryAttempt) {

                    log.warn(
                        "[KAFKA-RETRY] Intento={} topic={} key={} partition={} offset={} error={}",
                        deliveryAttempt,
                        record.topic(),
                        record.key(),
                        record.partition(),
                        record.offset(),
                        ex.getMessage()
                    );
                }

                @Override
                public void recovered(
                        org.apache.kafka.clients.consumer.ConsumerRecord<?, ?> record,
                        Exception ex) {

                    log.warn(
                        "[KAFKA-DLT] Mensaje recuperado topic={} destino={} partition={} offset={}",
                        record.topic(),
                        record.topic() + ".DLT",
                        record.partition(),
                        record.offset()
                    );
                }

                @Override
                public void recoveryFailed(
                        org.apache.kafka.clients.consumer.ConsumerRecord<?, ?> record,
                        Exception original,
                        Exception failure) {

                    log.error(
                        "[KAFKA-DLT] Error enviando mensaje a DLT topic={} offset={}",
                        record.topic(),
                        record.offset(),
                        failure
                    );
                }
            }
        );

        return errorHandler;
    }

    @PreDestroy
    public void cerrarProductorDlt() {

        if (dltTemplate != null) {
            dltTemplate.destroy();
        }

        if (dltFactory != null) {
            dltFactory.destroy();
        }
    }
}
package cl.duoc.eco360.kafkaadmin.config;

import java.util.HashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KafkaAdminConfig {

    @Bean(destroyMethod = "close")
    public AdminClient adminClient(

            @Value("${spring.kafka.bootstrap-servers}")
            String bootstrapServers,

            @Value("${eco360.kafka.admin.request-timeout-ms}")
            int requestTimeout,

            @Value("${eco360.kafka.admin.api-timeout-ms}")
            int apiTimeout) {

        Map<String, Object> propiedades = new HashMap<>();

        propiedades.put(
            AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG,
            bootstrapServers
        );

        propiedades.put(
            AdminClientConfig.CLIENT_ID_CONFIG,
            "eco360-kafka-admin"
        );

        propiedades.put(
            AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG,
            requestTimeout
        );

        propiedades.put(
            AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG,
            apiTimeout
        );

        return AdminClient.create(propiedades);
    }
}
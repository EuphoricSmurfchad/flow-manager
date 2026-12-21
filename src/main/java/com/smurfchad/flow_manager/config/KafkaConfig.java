package com.smurfchad.flow_manager.config;

import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.kafka.clients.admin.NewTopic;

import org.apache.kafka.common.config.TopicConfig;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.common.serialization.StringSerializer;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.kafka.autoconfigure.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.serializer.DelegatingByTypeSerializer;
import org.springframework.kafka.support.serializer.JacksonJsonSerializer;

import org.springframework.util.backoff.FixedBackOff;

import lombok.extern.slf4j.Slf4j;

@Configuration
@Slf4j
public class KafkaConfig {

        @Bean
        public NewTopic fileConversionRequestTopic(
                        @Value("${app.kafka.topics.file-conversion-request}") String topicName,
                        @Value("${app.kafka.topics.partitions}") Integer countPartitions,
                        @Value("${app.kafka.topics.replicas}") Integer countReplicas) {
                return TopicBuilder.name(topicName)
                                .partitions(countPartitions)
                                .replicas(countReplicas)
                                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                                .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
                                .build();
        }

        @Bean
        public NewTopic fileConversionResponseTopic(
                        @Value("${app.kafka.topics.file-conversion-response}") String topicName,
                        @Value("${app.kafka.topics.partitions}") Integer countPartitions,
                        @Value("${app.kafka.topics.replicas}") Integer countReplicas) {
                return TopicBuilder.name(topicName)
                                .partitions(countPartitions)
                                .replicas(countReplicas)
                                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                                .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
                                .build();
        }

        @Bean
        public NewTopic clearCacheTopic(
                        @Value("${app.kafka.topics.clear-cache-topic}") String topicName,
                        @Value("${app.kafka.topics.partitions}") Integer countPartitions,
                        @Value("${app.kafka.topics.replicas}") Integer countReplicas) {
                return TopicBuilder.name(topicName)
                                .partitions(countPartitions)
                                .replicas(countReplicas)
                                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                                .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
                                .build();
        }

        @Bean
        public DefaultErrorHandler errorHandler(KafkaProperties kafkaProperties) {
                Map<String, Object> props = kafkaProperties.buildProducerProperties();

                Map<Class<?>, Serializer<?>> keySerializers = new LinkedHashMap<>();
                keySerializers.put(byte[].class, new ByteArraySerializer());
                keySerializers.put(String.class, new StringSerializer());

                Map<Class<?>, Serializer<?>> valueSerializers = new LinkedHashMap<>();
                valueSerializers.put(byte[].class, new ByteArraySerializer());
                valueSerializers.put(String.class, new StringSerializer());
                valueSerializers.put(Object.class, new JacksonJsonSerializer<>());

                DelegatingByTypeSerializer keySerializer = new DelegatingByTypeSerializer(keySerializers, true);
                DelegatingByTypeSerializer valueSerializer = new DelegatingByTypeSerializer(valueSerializers, true);

                DefaultKafkaProducerFactory<Object, Object> dltPf = new DefaultKafkaProducerFactory<>(props,
                                keySerializer,
                                valueSerializer);

                DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(new KafkaTemplate<>(dltPf));
                return new DefaultErrorHandler((record, ex) -> {
                        log.error("Отправка в DLT. Topic: {}, partition: {}, offset: {}, причина: {}",
                                        record.topic(), record.partition(), record.offset(), ex.getMessage(), ex);
                        recoverer.accept(record, ex);
                },
                                new FixedBackOff(1000L, 2));
        }

        @Bean
        public NewTopic fileConversionDltTopic(
                        @Value("${app.kafka.topics.file-conversion-response}") String topicName,
                        @Value("${app.kafka.topics.partitions}") Integer countPartitions,
                        @Value("${app.kafka.topics.replicas}") Integer countReplicas) {
                return TopicBuilder.name(topicName + "-dlt")
                                .partitions(countPartitions)
                                .replicas(countReplicas)
                                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                                .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
                                .build();
        }

}

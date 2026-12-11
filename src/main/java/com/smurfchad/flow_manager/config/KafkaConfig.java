package com.smurfchad.flow_manager.config;

import org.apache.kafka.clients.admin.NewTopic;

import org.apache.kafka.common.config.TopicConfig;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String FILE_CONVERSION_REQUEST_TOPIC = "${app.kafka.topics.file-conversion-request}";
    public static final String FILE_CONVERSION_RESPONSE_TOPIC = "${app.kafka.topics.file-conversion-response}";

    @Bean
    public NewTopic fileConversionRequestTopic(@Value(FILE_CONVERSION_REQUEST_TOPIC) String topicName) {
        return TopicBuilder.name(topicName)
                .partitions(3)
                .replicas(3)
                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
                .build();
    }

    @Bean
    public NewTopic fileConversionResponseTopic(@Value(FILE_CONVERSION_RESPONSE_TOPIC) String topicName) {
        return TopicBuilder.name(topicName)
                .partitions(3)
                .replicas(3)
                .config(TopicConfig.RETENTION_MS_CONFIG, "86400000")
                .config(TopicConfig.RETENTION_BYTES_CONFIG, "524288000")
                .build();
    }

}

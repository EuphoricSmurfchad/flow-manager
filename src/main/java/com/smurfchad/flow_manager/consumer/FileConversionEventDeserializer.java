package com.smurfchad.flow_manager.consumer;

import org.apache.kafka.common.errors.SerializationException;
import org.apache.kafka.common.serialization.Deserializer;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.smurfchad.flow_manager.event.FileConversionFailEvent;
import com.smurfchad.flow_manager.event.FileConversionSuccessEvent;

public class FileConversionEventDeserializer implements Deserializer<Object> {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public Object deserialize(String topic, byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            JsonNode rootNode = objectMapper.readTree(data);
            if (rootNode.hasNonNull("url")) {
                return objectMapper.treeToValue(rootNode, FileConversionSuccessEvent.class);
            }

            return objectMapper.treeToValue(rootNode, FileConversionFailEvent.class);

        } catch (Exception e) {
            throw new SerializationException(e);
        }
    }

}

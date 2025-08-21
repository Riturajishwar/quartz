package quartz.quartz.utils;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import quartz.quartz.dto.ApiConfig;

@Converter
public class ApiConfigConverter implements AttributeConverter<ApiConfig, String> {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String convertToDatabaseColumn(ApiConfig attribute) {
        try {
            return attribute != null ? objectMapper.writeValueAsString(attribute) : null;
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting ApiConfig to JSON", e);
        }
    }

    @Override
    public ApiConfig convertToEntityAttribute(String dbData) {
        try {
            // Configure ObjectMapper to ignore unknown properties
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            return objectMapper.readValue(dbData, ApiConfig.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error converting JSON to ApiConfig: " + e.getMessage(), e);
        }
    }

}
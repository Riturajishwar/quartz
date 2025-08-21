package quartz.quartz.quartz;

import java.net.URI;

import org.quartz.JobExecutionContext;
import org.quartz.JobExecutionException;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import quartz.quartz.dto.ApiConfig;
import quartz.quartz.dto.AuthConfig;
import quartz.quartz.dto.JobExecutionRequest;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExternalProcessor extends QuartzProcessor {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        ApiConfig apiConfig = validateApiConfig(context);
        JobExecutionRequest request = buildExecutionRequest(context);

        try {
            String response = makeApiCall(apiConfig, request);
            log.info("API call successful. Response: {}", response);
        } catch (Exception e) {
            log.error("API call failed. Job: {}", context.getJobDetail().getKey().getName());
            throw new JobExecutionException("API call failed", e, false);
        }
    }

    private String makeApiCall(ApiConfig apiConfig, JobExecutionRequest request) {
        log.info("Calling API endpoint: {}", apiConfig.getUrl());

        HttpHeaders headers = new HttpHeaders();
        if (apiConfig.getHeaders() != null) {
            apiConfig.getHeaders().forEach(headers::add);
        }

        if (apiConfig.getAuth() != null) {
            applyAuth(headers, apiConfig.getAuth());
        }

        Object requestBody = apiConfig.getPayload() != null ? apiConfig.getPayload() : request;
        HttpEntity<Object> httpEntity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                URI.create(apiConfig.getUrl()),
                HttpMethod.valueOf(apiConfig.getMethod()),
                httpEntity,
                String.class
        );

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("API call failed with status: " + response.getStatusCode());
        }
        return response.getBody();
    }

    private void applyAuth(HttpHeaders headers, AuthConfig auth) {
        switch (auth.getType()) {
            case BASIC:
                headers.setBasicAuth(auth.getUsername(), auth.getPassword());
                break;
            case BEARER:
                String tokenPrefix = auth.getTokenPrefix() != null ? auth.getTokenPrefix() : "Bearer";
                headers.set("Authorization", tokenPrefix + " " + auth.getToken());
                break;
            case API_KEY:
                headers.set(auth.getTokenPrefix(), auth.getToken());
                break;
            case NONE:
                break;
            default:
                throw new IllegalArgumentException("Unsupported authentication type: " + auth.getType());
        }
    }

    private ApiConfig validateApiConfig(JobExecutionContext context) throws JobExecutionException {
        try {
            String apiConfigJson = context.getMergedJobDataMap().getString("apiConfig");
            ApiConfig apiConfig = objectMapper.readValue(apiConfigJson, ApiConfig.class);

            if (apiConfig.getUrl() == null || apiConfig.getUrl().isEmpty()) {
                throw new JobExecutionException("API configuration is not properly configured");
            }
            return apiConfig;
        } catch (Exception e) {
            throw new JobExecutionException("Failed to deserialize API config", e, false);
        }
    }

    private JobExecutionRequest buildExecutionRequest(JobExecutionContext context) {
        return JobExecutionRequest.builder()
                .jobName(context.getJobDetail().getKey().getName())
                .previousFireTime(context.getPreviousFireTime())
                .nextFireTime(context.getNextFireTime())
                .build();
    }
}

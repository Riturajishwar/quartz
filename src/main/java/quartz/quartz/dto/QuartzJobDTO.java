package quartz.quartz.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Data
@Builder
public class QuartzJobDTO {

    @NotBlank(message = "Job name cannot be blank")
    @NotEmpty(message = "Cron expression cannot be empty")
    @NotNull(message = "Cron expression cannot be null")
    @Pattern(regexp = "^[a-zA-Z0-9_-]+$", message = "Job name can only contain alphanumeric characters, hyphens and underscores")
    private String name;

    @NotBlank(message = "Cron expression cannot be blank")
    @NotEmpty(message = "Cron expression cannot be empty")
    @NotNull(message = "Cron expression cannot be null")
    private String expression;

    private String description;

    @NotNull(message = "API configuration cannot be null")
    @Valid
    private ApiConfig apiConfig;
}
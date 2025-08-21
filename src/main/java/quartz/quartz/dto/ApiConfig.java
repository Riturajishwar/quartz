package quartz.quartz.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiConfig {

    @NotBlank(message = "URL cannot be blank")
    @NotEmpty(message = "URL cannot be empty")
    @NotNull(message = "URL cannot be null")
    private String url;

    @NotNull(message = "HTTP method cannot be null")
    @NotEmpty(message = "HTTP method cannot be empty")
    @NotBlank(message = "HTTP method cannot be blank")
    private String method;

    private Map<String, String> headers;
    private Object payload;
    private AuthConfig auth;


    public void validateHttpMethod() {
        validateAllowedMethods();
    }

    private void validateAllowedMethods() {
        switch (method) {
            case "GET":
            case "POST":
            case "PUT":
            case "PATCH":
            case "DELETE":
                break;
            default:
                throw new IllegalArgumentException(
                        "Unsupported HTTP method: " + method + ". Allowed methods: GET, POST, PUT, PATCH, DELETE"
                );
        }
    }
}






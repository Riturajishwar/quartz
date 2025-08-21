package quartz.quartz.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthConfig {
    private AuthType type;
    private String username;
    private String password;
    private String token;
    private String tokenPrefix;
}
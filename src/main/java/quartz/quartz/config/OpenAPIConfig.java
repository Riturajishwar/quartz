package quartz.quartz.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenAPIConfig {

    @Bean
    public OpenAPI dsiDosaPimOpenApi() {
        return new OpenAPI()
                .info(new Info().title("Scheduler Service For dsi-dosa-india")
                        .description("Application to perform operation on job scheduler")
                        .version("v1.0.0"));
    }
}

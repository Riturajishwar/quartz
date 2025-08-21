package quartz.quartz.utils;


import org.springframework.stereotype.Component;
import quartz.quartz.domain.QuartzJob;
import quartz.quartz.dto.QuartzJobDTO;

@Component
public class CommonMapper {

    public QuartzJob mapDtoToEntity(QuartzJobDTO dto) {
        return QuartzJob.builder()
                .name(dto.getName())
                .expression(dto.getExpression())
                .description(dto.getDescription())
                .apiConfig(dto.getApiConfig())
                .build();
    }

}

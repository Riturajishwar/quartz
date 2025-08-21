package quartz.quartz.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobExecutionRequest {
    private String apiUrl;
    private String jobName;
    private Date previousFireTime;
    private Date nextFireTime;

}
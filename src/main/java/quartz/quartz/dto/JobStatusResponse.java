package quartz.quartz.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.quartz.JobDataMap;
import org.quartz.Trigger;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JobStatusResponse {
    private String jobName;
    private String group;
    private boolean jobExists;
    private String jobClass;
    private String description;
    private JobDataMap jobDataMap;
    private Date nextFireTime;
    private Date previousFireTime;
    private Date fireTime;
    private Long runTime;
    private Trigger.TriggerState triggerState;
    private String cronExpression;
    private boolean currentlyExecuting;
    private boolean mayFireAgain;
    private boolean hasMisfired;
    private List<TriggerStatus> triggers;

    @Getter
    @Setter
    @NoArgsConstructor
    public static class TriggerStatus {
        private String triggerName;
        private String triggerGroup;
        private Trigger.TriggerState state;
        private Date nextFireTime;
        private Date previousFireTime;
        private Date startTime;
        private Date endTime;
        private Date finalFireTime;
        private boolean mayFireAgain;
        private int priority;
        private int misfireInstruction;
        private String calendarName;
        private String cronExpression;
        private String description;
        private String triggerKey;

    }

}
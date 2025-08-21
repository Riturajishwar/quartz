package quartz.quartz.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.quartz.CronScheduleBuilder;
import org.quartz.CronTrigger;
import org.quartz.JobBuilder;
import org.quartz.JobDetail;
import org.quartz.JobExecutionContext;
import org.quartz.JobKey;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.quartz.Trigger;
import org.quartz.TriggerBuilder;
import org.quartz.TriggerKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.quartz.SchedulerFactoryBean;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import quartz.quartz.domain.QuartzJob;
import quartz.quartz.dto.JobStatusResponse;
import quartz.quartz.quartz.ExternalProcessor;
import quartz.quartz.repository.IQuartzJobRepository;

@Slf4j
@Service
public class QuartzJobService {

	@Autowired
	IQuartzJobRepository quartzJobRepository;

	@Autowired
	SchedulerFactoryBean schedulerFactoryBean;

	@Transactional
	public QuartzJob create(QuartzJob job) throws Exception {
		if (quartzJobRepository.findByName(job.getName()) != null) {
			throw new IllegalArgumentException("Job with name " + job.getName() + " already exists");
		}

		Scheduler scheduler = schedulerFactoryBean.getScheduler();
		JobDetail jobDetail = jobDetail(job);
		Trigger trigger = jobTrigger(jobDetail, job);

		scheduler.addJob(jobDetail, false);
		scheduler.scheduleJob(trigger);

		return quartzJobRepository.save(job);
	}

	@Transactional
	public QuartzJob update(QuartzJob job) throws Exception {
		QuartzJob existingJob = quartzJobRepository.findByName(job.getName());
		if (existingJob == null) {
			throw new IllegalArgumentException("Job with name " + job.getName() + " not found");
		}
		existingJob.setExpression(job.getExpression());
		existingJob.setDescription(job.getDescription());
		existingJob.setApiConfig(job.getApiConfig());
		Scheduler scheduler = schedulerFactoryBean.getScheduler();
		JobDetail jobDetail = jobDetail(existingJob);
		Trigger trigger = jobTrigger(jobDetail, existingJob);

		scheduler.addJob(jobDetail, true);
		scheduler.rescheduleJob(trigger.getKey(), trigger);

		return quartzJobRepository.save(existingJob);
	}

	@Transactional
	public void deleteJob(String jobName) {
		try {
			Scheduler scheduler = schedulerFactoryBean.getScheduler();
			QuartzJob job = quartzJobRepository.findByName(jobName);

			if (job == null) {
				throw new IllegalArgumentException("Job not found: " + jobName);
			}

			JobKey jobKey = new JobKey(jobName);
			TriggerKey triggerKey = new TriggerKey(jobName);

			if (scheduler.checkExists(triggerKey)) {
				scheduler.unscheduleJob(triggerKey);
			}
			if (scheduler.checkExists(jobKey)) {
				scheduler.deleteJob(jobKey);
			}

			quartzJobRepository.delete(job);

		} catch (SchedulerException e) {
			log.error("Error deleting job: {}", jobName, e);
			throw new RuntimeException("Failed to delete job", e);
		}
	}

	public List<QuartzJob> retrieveAllJobs() {
		return quartzJobRepository.findAll();
	}

	public void startTrigger(String name) throws SchedulerException, ClassNotFoundException {
		Scheduler scheduler = schedulerFactoryBean.getScheduler();
		QuartzJob job = quartzJobRepository.findByName(name);

		if (job == null) {
			log.error("Job not found in database: {}", name);
			throw new IllegalArgumentException("Job not found: " + name);
		}

		if (!scheduler.isStarted()) {
			log.info("Starting Quartz scheduler...");
			scheduler.start();
		}

		JobDetail jobDetail = jobDetail(job);
		Trigger trigger = jobTrigger(jobDetail, job);


		log.info("Attempting to schedule job: {}", jobDetail.getKey());
		log.info("Cron Expression: {}", job.getExpression());
		log.info("API URL: {}", job.getApiConfig().getUrl());


		if (scheduler.checkExists(jobDetail.getKey())) {
			log.debug("Updating existing job: {}", jobDetail.getKey());
			scheduler.addJob(jobDetail, true, true); // Update job and triggers
		} else {
			log.debug("Registering new job: {}", jobDetail.getKey());
			scheduler.addJob(jobDetail, true);
		}


		if (scheduler.checkExists(trigger.getKey())) {
			log.info("Rescheduling existing trigger: {}", trigger.getKey());
			scheduler.rescheduleJob(trigger.getKey(), trigger);
		} else {
			log.info("Scheduling new trigger: {}", trigger.getKey());
			scheduler.scheduleJob(trigger);
		}

		Trigger.TriggerState state = scheduler.getTriggerState(trigger.getKey());
		Date nextFireTime = scheduler.getTrigger(trigger.getKey()).getNextFireTime();
		log.info("Job scheduling completed. State: {}, Next Execution: {}", state, nextFireTime);
	}

	public Trigger jobTrigger(JobDetail detail, QuartzJob job) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			String apiConfigJson = objectMapper.writeValueAsString(job.getApiConfig());

			return TriggerBuilder.newTrigger()
					.forJob(detail)
					.withIdentity(job.getName())
					.startNow()
					.withDescription(job.getDescription())
					.usingJobData("apiConfig", apiConfigJson)  // Store as JSON string
					.withSchedule(CronScheduleBuilder.cronSchedule(job.getExpression()))
					.build();
		} catch (JsonProcessingException e) {
			throw new RuntimeException("Failed to serialize API config", e);
		}
	}

	public JobDetail jobDetail(QuartzJob job) {
		try {
			ObjectMapper objectMapper = new ObjectMapper();
			String apiConfigJson = objectMapper.writeValueAsString(job.getApiConfig());

			return JobBuilder.newJob(ExternalProcessor.class)
					.withIdentity(job.getName())
					.withDescription(job.getDescription())
					.usingJobData("apiConfig", apiConfigJson)
					.storeDurably(true)
					.requestRecovery(true)
					.build();
		} catch (JsonProcessingException e) {
			throw new RuntimeException("Failed to serialize API config", e);
		}
	}

	public void pauseTrigger(String jobName, String jobGroup) throws SchedulerException {
		QuartzJob job = quartzJobRepository.findByName(jobName);
		if (job == null) {
			throw new IllegalArgumentException("Job not found: " + jobName);
		}
		Scheduler scheduler = schedulerFactoryBean.getScheduler();
		JobKey jobKey = new JobKey(jobName, jobGroup);
		if (!scheduler.checkExists(jobKey)) {
			throw new SchedulerException("Job not found: " + jobKey);
		}
		scheduler.pauseJob(jobKey);
	}

	public void resumeTrigger(String jobName) throws SchedulerException {
		Scheduler scheduler = schedulerFactoryBean.getScheduler();
		QuartzJob job = quartzJobRepository.findByName(jobName);

		if (job == null) {
			throw new IllegalArgumentException("Job not found: " + jobName);
		}
		TriggerKey triggerKey = new TriggerKey(jobName);
		if (scheduler.checkExists(triggerKey)) {
			scheduler.resumeTrigger(triggerKey);
		} else {
			log.error("Trigger not found: {}", triggerKey);
		}
	}

	public void stopTrigger(String jobName) throws SchedulerException {
		Scheduler scheduler = schedulerFactoryBean.getScheduler();
		QuartzJob job = quartzJobRepository.findByName(jobName);

		if (job == null) {
			throw new IllegalArgumentException("Job not found: " + jobName);
		}
		TriggerKey triggerKey = new TriggerKey(jobName);
		if (scheduler.checkExists(triggerKey)) {
			scheduler.unscheduleJob(triggerKey);
		} else {
			log.error("Trigger not found: {}", triggerKey);
		}
	}

	public JobStatusResponse getJobStatus(String jobName, String group) throws SchedulerException {
		QuartzJob job = quartzJobRepository.findByName(jobName);
		if (job == null) {
			throw new IllegalArgumentException("Job not found: " + jobName);
		}
		Scheduler scheduler = schedulerFactoryBean.getScheduler();
		JobKey jobKey = new JobKey(jobName, group);

		if (!scheduler.checkExists(jobKey)) {
			return new JobStatusResponse(jobName, group, false, null, null, null, null, null, null, null, null, null, false, false, false, null);
		}

		JobDetail jobDetail = scheduler.getJobDetail(jobKey);
		List<? extends Trigger> triggers = scheduler.getTriggersOfJob(jobKey);

		JobStatusResponse response = new JobStatusResponse();
		response.setJobName(jobName);
		response.setGroup(group);
		response.setJobExists(true);
		response.setJobClass(jobDetail.getJobClass().getName());
		response.setDescription(jobDetail.getDescription());
		response.setJobDataMap(jobDetail.getJobDataMap());

		List<JobStatusResponse.TriggerStatus> triggerStatuses = new ArrayList<>();
		Set<Trigger.TriggerState> allStates = new HashSet<>();
		boolean currentlyExecuting = false;
		boolean mayFireAgain = false;
		boolean hasMisfired = false;

		List<JobExecutionContext> executingJobs = scheduler.getCurrentlyExecutingJobs();
		for (JobExecutionContext executingJob : executingJobs) {
			if (executingJob.getJobDetail().getKey().equals(jobKey)) {
				currentlyExecuting = true;
				response.setCurrentlyExecuting(true);
				response.setFireTime(executingJob.getFireTime());
				response.setRunTime(executingJob.getJobRunTime());
				break;
			}
		}

		for (Trigger trigger : triggers) {
			Trigger.TriggerState state = scheduler.getTriggerState(trigger.getKey());
			allStates.add(state);

			JobStatusResponse.TriggerStatus triggerStatus = new JobStatusResponse.TriggerStatus();
			triggerStatus.setTriggerKey(trigger.getKey().toString());
			triggerStatus.setState(state);
			triggerStatus.setNextFireTime(trigger.getNextFireTime());
			triggerStatus.setPreviousFireTime(trigger.getPreviousFireTime());
			triggerStatus.setStartTime(trigger.getStartTime());
			triggerStatus.setEndTime(trigger.getEndTime());
			triggerStatus.setMayFireAgain(trigger.mayFireAgain());
			triggerStatus.setPriority(trigger.getPriority());
			triggerStatus.setMisfireInstruction(trigger.getMisfireInstruction());

			if (trigger instanceof CronTrigger) {
				triggerStatus.setCronExpression(((CronTrigger) trigger).getCronExpression());
				response.setCronExpression(((CronTrigger) trigger).getCronExpression());
			}

			if (scheduler.getTriggerState(trigger.getKey()) == Trigger.TriggerState.BLOCKED) {
				hasMisfired = true;
			}

			mayFireAgain = mayFireAgain || trigger.mayFireAgain();
			triggerStatuses.add(triggerStatus);
		}

		response.setTriggers(triggerStatuses);
		response.setMayFireAgain(mayFireAgain);
		response.setHasMisfired(hasMisfired);

		Trigger.TriggerState overallState = determineOverallState(allStates, currentlyExecuting);
		response.setTriggerState(overallState);

		if (!triggerStatuses.isEmpty()) {
			response.setNextFireTime(triggerStatuses.get(0).getNextFireTime());
			response.setPreviousFireTime(triggerStatuses.get(0).getPreviousFireTime());
		}

		return response;
	}

	protected Trigger.TriggerState determineOverallState(Set<Trigger.TriggerState> states, boolean currentlyExecuting) {
		if (currentlyExecuting) {
			return Trigger.TriggerState.NORMAL;
		}
		if (states.contains(Trigger.TriggerState.ERROR)) {
			return Trigger.TriggerState.ERROR;
		}
		if (states.contains(Trigger.TriggerState.BLOCKED)) {
			return Trigger.TriggerState.BLOCKED;
		}
		if (states.contains(Trigger.TriggerState.PAUSED)) {
			return Trigger.TriggerState.PAUSED;
		}
		if (states.contains(Trigger.TriggerState.COMPLETE)) {
			return Trigger.TriggerState.COMPLETE;
		}
		if (states.contains(Trigger.TriggerState.NORMAL)) {
			return Trigger.TriggerState.NORMAL;
		}

		return Trigger.TriggerState.NONE;
	}
}

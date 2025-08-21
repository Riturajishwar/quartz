package quartz.quartz.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import quartz.quartz.domain.QuartzJob;
import quartz.quartz.dto.JobStatusResponse;
import quartz.quartz.dto.QuartzJobDTO;
import quartz.quartz.service.QuartzJobService;
import quartz.quartz.utils.CommonMapper;

import java.util.Collections;

@Slf4j
@RestController
@RequestMapping("/jobs")
@Validated
public class SchedulerController {

	@Autowired
	private QuartzJobService quartzJobService;

	@Autowired
	private CommonMapper commonMapper;

	@PostMapping("register")
	public ResponseEntity<?> createJob(@Valid @RequestBody QuartzJobDTO request) throws Exception {
		log.info("Creating new job: {}", request.getName());
		request.getApiConfig().validateHttpMethod();
		QuartzJob quartzJob = commonMapper.mapDtoToEntity(request);
		return ResponseEntity.ok(quartzJobService.create(quartzJob));
	}

	@PostMapping("update")
	public ResponseEntity<?> updateJob(@Valid @RequestBody QuartzJobDTO request) throws Exception {
		log.info("Updating job: {}", request.getName());
		request.getApiConfig().validateHttpMethod();
		QuartzJob quartzJob = commonMapper.mapDtoToEntity(request);
		return ResponseEntity.ok(quartzJobService.update(quartzJob));
	}

	@GetMapping("job-list")
	public ResponseEntity<?> retriveJob() {
		return ResponseEntity.ok(quartzJobService.retrieveAllJobs());
	}

	@PostMapping("start/{name}")
	public ResponseEntity<?> executeTrigger(@PathVariable("name") String name) {
		try {
			log.info("Request received to start job: {}", name);
			quartzJobService.startTrigger(name);
			log.info("Successfully processed start request for: {}", name);
			return ResponseEntity.ok().body(Collections.singletonMap("message", "Job started successfully"));
		} catch (SchedulerException e) {
			String errorMsg = "Scheduling error for job: " + name;
			log.error(errorMsg + " - {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.CONFLICT)
					.body(Collections.singletonMap("error", errorMsg));
		} catch (IllegalArgumentException e) {
			String errorMsg = "Invalid job name: " + name;
			log.warn(errorMsg);
			return ResponseEntity.badRequest()
					.body(Collections.singletonMap("error", errorMsg));
		} catch (Exception e) {
			String errorMsg = "Unexpected error starting job: " + name;
			log.error(errorMsg + " - {}", e.getMessage(), e);
			return ResponseEntity.internalServerError()
					.body(Collections.singletonMap("error", errorMsg));
		}
	}
	@GetMapping("/status/{jobName}")
	public ResponseEntity<JobStatusResponse> getJobStatus(
			@PathVariable String jobName,
			@RequestParam(defaultValue = "DEFAULT") String group) {
		try {
			JobStatusResponse response = quartzJobService.getJobStatus(jobName, group);
			return response.isJobExists()
					? ResponseEntity.ok(response)
					: ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		} catch (SchedulerException e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}
	}
	@PostMapping("pause/{name}")
	public ResponseEntity<?> pauseTrigger(@PathVariable("name") String name
			,@RequestParam(defaultValue = "DEFAULT") String group) {
		try {
			quartzJobService.pauseTrigger(name,group);
			return ResponseEntity.ok("Job paused successfully");
		} catch (SchedulerException e) {
			log.error(e.getMessage());
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}

	@PostMapping("stop/{name}")
	public ResponseEntity<?> stopTrigger(@PathVariable("name") String name) {
		try {
			quartzJobService.stopTrigger(name);
			return ResponseEntity.ok().body(Collections.singletonMap("message", "Job stopped successfully"));
		} catch (SchedulerException e) {
			log.error(e.getMessage());
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}

	@PostMapping("resume/{name}")
	public ResponseEntity<?> resumeTrigger(@PathVariable("name") String name) {
		try {
			quartzJobService.resumeTrigger(name);
			return ResponseEntity.ok().body(Collections.singletonMap("message","Job resumed successfully"));
		} catch (SchedulerException e) {
			log.error(e.getMessage());
			return ResponseEntity.internalServerError().body(e.getMessage());
		}
	}

	@DeleteMapping("/delete/{jobName}")
	public ResponseEntity<String> deleteJob(@PathVariable String jobName) {
			quartzJobService.deleteJob(jobName);
			return ResponseEntity.ok("Job deleted successfully");
	}
}

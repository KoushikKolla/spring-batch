package com.example.springbatch.controller;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.JobParameters;
import org.springframework.batch.core.JobParametersBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class JobController {

    private final JobLauncher jobLauncher;
    private final Job job;

    public JobController(JobLauncher jobLauncher,
                         Job job) {

        this.jobLauncher = jobLauncher;
        this.job = job;
    }

    @PostMapping("/run-job")
    public ResponseEntity<String> runJob() {

        try {

            JobParameters jobParameters =
                    new JobParametersBuilder()
                            .addString("inputFile", "persons.csv")
                            .addLong("time", System.currentTimeMillis())
                            .toJobParameters();

            jobLauncher.run(job, jobParameters);

            return ResponseEntity.ok("Job Started Successfully");

        } catch (Exception e) {

            return ResponseEntity.internalServerError()
                    .body("Job Failed: " + e.getMessage());
        }
    }
}

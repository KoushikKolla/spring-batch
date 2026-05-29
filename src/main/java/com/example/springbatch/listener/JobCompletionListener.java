package com.example.springbatch.listener;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;

public class JobCompletionListener
        implements JobExecutionListener {

    @Override
    public void beforeJob(JobExecution jobExecution) {

        System.out.println("JOB STARTED");
    }

    @Override
    public void afterJob(JobExecution jobExecution) {

        if (jobExecution.getStatus() == BatchStatus.COMPLETED) {

            System.out.println("JOB COMPLETED SUCCESSFULLY");
        }

        else if (jobExecution.getStatus() == BatchStatus.FAILED) {

            System.out.println("JOB FAILED");
        }
    }
}
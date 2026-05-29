package com.example.springbatch.listener;

import org.springframework.batch.core.ExitStatus;
import org.springframework.batch.core.StepExecution;
import org.springframework.batch.core.StepExecutionListener;

public class StepMonitoringListener
        implements StepExecutionListener {

    @Override
    public void beforeStep(StepExecution stepExecution) {

        System.out.println("STEP STARTED: "
                + stepExecution.getStepName());
    }

    @Override
    public ExitStatus afterStep(StepExecution stepExecution) {

        System.out.println("STEP COMPLETED: "
                + stepExecution.getStepName());

        System.out.println("Read Count: "
                + stepExecution.getReadCount());

        System.out.println("Write Count: "
                + stepExecution.getWriteCount());

        System.out.println("Skip Count: "
                + stepExecution.getSkipCount());

        System.out.println("Status: "
                + stepExecution.getStatus());

        return stepExecution.getExitStatus();
    }
}
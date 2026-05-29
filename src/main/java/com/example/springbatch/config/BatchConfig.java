package com.example.springbatch.config;

import com.example.springbatch.listener.CustomSkipListener;
import com.example.springbatch.listener.JobCompletionListener;
import com.example.springbatch.listener.StepMonitoringListener;
import com.example.springbatch.model.Person;
import com.example.springbatch.processor.PersonProcessor;
import com.example.springbatch.tasklet.GreetingTasklet;
import com.example.springbatch.writer.PersonWriter;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.SkipListener;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.launch.JobLauncher;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.database.JpaItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.transform.BeanWrapperFieldExtractor;
import org.springframework.batch.item.file.transform.DelimitedLineAggregator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.beans.factory.annotation.Value;
@Configuration

public class BatchConfig {
    @Bean
    @StepScope
    public FlatFileItemReader<Person> reader(
            @Value("#{jobParameters['inputFile']}") String inputFile) {

        return new FlatFileItemReaderBuilder<Person>()
                .name("personReader")
                .resource(new ClassPathResource(inputFile))
                .delimited()
                .names("firstName", "lastName", "age")
                .linesToSkip(1)
                .fieldSetMapper(new BeanWrapperFieldSetMapper<>() {{
                    setTargetType(Person.class);
                }})
                .build();
    }

    @Bean
    public PersonProcessor processor() {
        return new PersonProcessor();
    }

    @Bean
    public JpaItemWriter<Person> writer(EntityManagerFactory entityManagerFactory) {

        JpaItemWriter<Person> writer = new JpaItemWriter<>();

        writer.setEntityManagerFactory(entityManagerFactory);

        return writer;
    }

    @Bean
    public GreetingTasklet greetingTasklet() {
        return new GreetingTasklet();
    }
    @Bean
    public Step greetingStep(JobRepository jobRepository,
                             PlatformTransactionManager transactionManager) {

        return new StepBuilder("greetingStep", jobRepository)
                .tasklet(greetingTasklet(), transactionManager)
                .build();
    }
    @Bean
    public CustomSkipListener skipListener() {
        return new CustomSkipListener();
    }
    @Bean
    public JobCompletionListener jobCompletionListener() {
        return new JobCompletionListener();
    }
    @Bean
    public StepMonitoringListener stepMonitoringListener() {
        return new StepMonitoringListener();
    }

    @Bean
    public Step step1(JobRepository jobRepository,
                      PlatformTransactionManager transactionManager, FlatFileItemReader<Person> reader, CustomSkipListener skipListener,StepMonitoringListener stepMonitoringListener,JpaItemWriter<Person> writer) {

        return new StepBuilder("step1", jobRepository)
                .<Person, Person>chunk(3, transactionManager)
                .reader(reader)
                .processor(processor())
                .writer(writer)
                .faultTolerant()
                .skip(Exception.class)
                .skipLimit(10)
                .retry(RuntimeException.class)
                .retryLimit(3)
                .listener(skipListener)
                .listener(stepMonitoringListener)
                .build();
    }

    @Bean
    public Job job(JobRepository jobRepository,
                   Step step1,Step greetingStep,JobCompletionListener jobCompletionListener) {

        return new JobBuilder("personJob", jobRepository)
                .listener(jobCompletionListener)
                .start(greetingStep)
                .next(step1)
                .build();
    }
}
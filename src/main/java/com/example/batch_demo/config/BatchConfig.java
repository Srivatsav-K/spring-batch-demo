package com.example.batch_demo.config;

import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.FlatFileItemWriter;
import org.springframework.batch.item.file.builder.FlatFileItemReaderBuilder;
import org.springframework.batch.item.file.builder.FlatFileItemWriterBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.PlatformTransactionManager;

import com.example.batch_demo.service.BatchJobCompletedListener;
import com.example.batch_demo.service.TaskItemProcessor;

@Configuration
public class BatchConfig {

  // Reader : Reads from a resource. Brings in data one record at a time.
  // Below config defines how input is given to spring batch for processing
  @Bean
  public FlatFileItemReader<String> reader() {
    return new FlatFileItemReaderBuilder<String>()
        .name("csv-reader")
        .resource(new ClassPathResource("data-file.csv"))
        // Tells what should happen with the file (takes each line from CSV and gives as
        // input to our ItemProcessor)
        .lineMapper((line, lineNumber) -> line)
        .build();
  }

  // Writer : Gets the result of ItemProcessor. Saves it somewhere
  @Bean
  public FlatFileItemWriter<String> writer() {
    String fileResourcePath = "src/main/resources/masked-data.csv";

    return new FlatFileItemWriterBuilder<String>()
        .name("csv-writer")
        .resource(new FileSystemResource(fileResourcePath))
        // output string of Itemprocessor will be pushed to the file line by line
        .lineAggregator(item -> item)
        .build();
  }

  @Bean
  public Step maskingStep(JobRepository jobRepository,
      PlatformTransactionManager platformTransactionManager,
      FlatFileItemReader<String> reader,
      TaskItemProcessor taskItemProcessor,
      FlatFileItemWriter<String> writer) {

    // repository is used by spring batch to keep track of where we are and store
    // metadata
    return new StepBuilder("masking-step", jobRepository)
        // chunks and commits the transaction after 2 items are proceesed and written to
        // the destination
        .<String, String>chunk(2, platformTransactionManager)
        .reader(reader)
        .processor(taskItemProcessor)
        .writer(writer)
        .build();
  }

  @Bean
  public Job maskingJob(JobRepository jobRepository, Step maskingStep, BatchJobCompletedListener listener) {

    return new JobBuilder("masking-job", jobRepository)
        .start(maskingStep)
        // We can chain multiple steps here
        // .next(Step)
        .listener(listener)
        .build();
  }
}
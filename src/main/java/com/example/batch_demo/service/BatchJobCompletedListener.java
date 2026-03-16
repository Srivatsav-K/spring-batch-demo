package com.example.batch_demo.service;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.springframework.batch.core.BatchStatus;
import org.springframework.batch.core.JobExecution;
import org.springframework.batch.core.JobExecutionListener;
import org.springframework.stereotype.Component;

@Component
public class BatchJobCompletedListener implements JobExecutionListener {

  @Override
  public void afterJob(JobExecution jobExecution) {
    if (jobExecution.getStatus() == BatchStatus.COMPLETED) {
      String filePath = "src/main/resources/masked-data.csv";

      try (Stream<String> lines = Files.lines(Paths.get(filePath))) {
        lines.forEach(System.out::println);
      } catch (Exception e) {
        e.printStackTrace();
      }

    }
  }
}

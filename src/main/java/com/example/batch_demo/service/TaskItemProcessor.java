package com.example.batch_demo.service;

import org.springframework.batch.item.ItemProcessor;
import org.springframework.stereotype.Component;

@Component
public class TaskItemProcessor implements ItemProcessor<String, String> {

  @Override
  public String process(String message) throws Exception {
    String maskedMessage = message.replaceAll("\\d", "*");

    return maskedMessage;
  }

}

package com.example.batch_demo.controllers;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/greet")
public class GreetController {

  @GetMapping
  public String getMethodName(@RequestParam(required = false) String name) {
    String username = name == null ? "user" : name;
    return "Hello" + " " + username;
  }
}

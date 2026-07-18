package com.learn.controller;

import com.learn.AppProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AppController {

  private final AppProperties appProperties;

  @GetMapping()
  public String hello() {
    return "Hello World from : " + appProperties.developerName();
  }
}

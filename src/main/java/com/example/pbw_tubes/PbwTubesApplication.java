package com.example.pbw_tubes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@EnableAspectJAutoProxy
@SpringBootApplication
public class PbwTubesApplication {

  public static void main(String[] args) {
    SpringApplication.run(PbwTubesApplication.class, args);
  }

}

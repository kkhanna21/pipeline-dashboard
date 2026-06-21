package com.kkhanna.pipeline;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class PipelineDashboardApplication {

    public static void main(String[] args) {
        SpringApplication.run(PipelineDashboardApplication.class, args);
    }
}

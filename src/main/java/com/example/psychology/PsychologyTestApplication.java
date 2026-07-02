package com.example.psychology;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AiProperties.class)
public class PsychologyTestApplication {

    public static void main(String[] args) {
        SpringApplication.run(PsychologyTestApplication.class, args);
    }
}

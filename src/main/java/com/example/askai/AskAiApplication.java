package com.example.askai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class AskAiApplication {
    public static void main(String[] args) {
        SpringApplication.run(AskAiApplication.class, args);
    }
}

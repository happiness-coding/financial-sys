package com.company.apps.workflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.company.apps")
public class AppsWorkflowManagerApplication {
    public static void main(String[] args) {
        SpringApplication.run(AppsWorkflowManagerApplication.class, args);
    }
}

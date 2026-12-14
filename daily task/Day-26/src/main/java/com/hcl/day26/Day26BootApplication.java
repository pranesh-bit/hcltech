package com.hcl.day26;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Day26BootApplication {

    public static void main(String[] args) {
        SpringApplication.run(Day26BootApplication.class, args);
    }
}

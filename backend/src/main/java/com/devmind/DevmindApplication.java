package com.devmind;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class DevmindApplication {

    public static void main(String[] args) {
        SpringApplication.run(DevmindApplication.class, args);
    }
}

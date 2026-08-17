package com.ezviz.aiot.safety;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class EzvizAiotSafetyApplication {

    public static void main(String[] args) {
        SpringApplication.run(EzvizAiotSafetyApplication.class, args);
    }
}

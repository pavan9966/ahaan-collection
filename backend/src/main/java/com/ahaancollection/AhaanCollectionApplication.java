package com.ahaancollection;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.ahaancollection.config.AppProperties;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(AppProperties.class)
public class AhaanCollectionApplication {
    public static void main(String[] args) {
        SpringApplication.run(AhaanCollectionApplication.class, args);
    }
}

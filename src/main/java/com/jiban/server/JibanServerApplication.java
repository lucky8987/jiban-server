package com.jiban.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class JibanServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(JibanServerApplication.class, args);
    }
}

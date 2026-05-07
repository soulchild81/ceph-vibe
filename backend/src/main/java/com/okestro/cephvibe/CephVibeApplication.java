package com.okestro.cephvibe;

import com.okestro.cephvibe.config.CephProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(CephProperties.class)
public class CephVibeApplication {

    public static void main(String[] args) {
        SpringApplication.run(CephVibeApplication.class, args);
    }
}

package com.outfit.assistant;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.outfit.assistant.module.**.mapper")
public class OutfitAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(OutfitAssistantApplication.class, args);
    }
}

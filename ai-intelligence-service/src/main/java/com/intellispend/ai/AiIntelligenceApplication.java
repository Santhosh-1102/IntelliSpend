package com.intellispend.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import com.intellispend.common.exception.GlobalExceptionHandler;

@SpringBootApplication
@Import(GlobalExceptionHandler.class)
public class AiIntelligenceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiIntelligenceApplication.class, args);
    }
}

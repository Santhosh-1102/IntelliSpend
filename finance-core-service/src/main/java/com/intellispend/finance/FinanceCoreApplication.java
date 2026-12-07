package com.intellispend.finance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import com.intellispend.common.exception.GlobalExceptionHandler;

@SpringBootApplication
@Import(GlobalExceptionHandler.class)
public class FinanceCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinanceCoreApplication.class, args);
    }
}

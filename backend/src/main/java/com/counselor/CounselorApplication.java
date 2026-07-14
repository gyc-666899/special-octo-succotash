package com.counselor;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.counselor.mapper")
public class CounselorApplication {
    public static void main(String[] args) {
        SpringApplication.run(CounselorApplication.class, args);
    }
}

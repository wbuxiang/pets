package com.qijun.petboard.petboardbackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(scanBasePackages = "com.qijun.petboard")
@MapperScan("com.qijun.petboard.petsystem.mapper")
@EnableScheduling // 启用定时任务
public class PetBoardBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(PetBoardBackendApplication.class, args);
    }

}

package org.wms.chargingsystem;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling; // 🌟 引入定时任务

@SpringBootApplication
@EnableScheduling // 🌟 启动定时任务引擎
public class ChargingSystemApplication {
    public static void main(String[] args) {
        SpringApplication.run(ChargingSystemApplication.class, args);
    }
}

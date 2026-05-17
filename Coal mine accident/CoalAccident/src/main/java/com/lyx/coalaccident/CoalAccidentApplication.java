package com.lyx.coalaccident;

import com.lyx.coalaccident.mapper.CoalMineMapper;
import com.lyx.coalaccident.websocket.CoalMineApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import jakarta.annotation.PostConstruct;

@SpringBootApplication
@EnableScheduling
public class CoalAccidentApplication {

    @Autowired
    private CoalMineMapper coalMineMapper;

    public static void main(String[] args) {
        SpringApplication.run(CoalAccidentApplication.class, args);
    }

    @PostConstruct
    public void init() {
        // 将CoalMineMapper注入到工具类中，供MonitoringDataSimulator使用
        CoalMineApplicationContext.setCoalMineMapper(coalMineMapper);
    }
}

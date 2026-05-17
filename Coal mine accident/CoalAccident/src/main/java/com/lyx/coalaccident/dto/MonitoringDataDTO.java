package com.lyx.coalaccident.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MonitoringDataDTO {
    private Long id;
    @NotNull(message = "监测日期不能为空")
    private LocalDateTime monitoringDate;

    // 气体监测
    private Double gasConcentration;
    private Double coConcentration;
    private Double oxygenConcentration;
    private Double co2Concentration;
    private Double h2sConcentration;

    // 环境监测
    private Double temperature;
    private Double humidity;
    private Double pressure;

    // 通风监测
    private Double ventilationRate;
    private Double windSpeed;
    private Double windPressure;
    private Integer fanStatus;

    // 火灾监测
    private Double smokeConcentration;

    // 顶板与冲击地压监测
    private Double roofDisplacement;
    private Double anchorStress;
    private Integer microseismicCount;

    // 水害监测
    private Double waterInflow;
    private Double waterLevel;

    // 设备安全监测
    private Double shearerCurrent;
    private Double shearerTemperature;
    private Integer conveyorStatus;
    private Double winchSpeed;
    private Double voltage;
    private Double electricCurrent;

    // 其他
    private Double dustConcentration;
    private Boolean isNormal;
    private String notes;
    @NotNull(message = "煤矿ID不能为空")
    private Long coalMineId;
}

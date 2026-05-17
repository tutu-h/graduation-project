package com.lyx.coalaccident.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor @AllArgsConstructor
@TableName("evaluation_test")
public class EvaluationTest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long coalMineId;
    private Double gasConcentration, coConcentration, oxygenConcentration, co2Concentration, h2sConcentration;
    private Double temperature, humidity, pressure;
    private Double ventilationRate, windSpeed, windPressure;
    private Integer fanStatus;
    private Double smokeConcentration, roofDisplacement, anchorStress;
    private Integer microseismicCount;
    private Double waterInflow, waterLevel, shearerCurrent, shearerTemperature;
    private Integer conveyorStatus;
    private Double winchSpeed, voltage, electricCurrent, dustConcentration;
    // 标准答案标签
    private Integer isAnomaly;
    private String anomalyType;
    private String description;
}

package com.lyx.coalaccident.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("monitoring_data")
public class MonitoringData {

    @TableId(type = IdType.AUTO)
    private Long id;

    private LocalDateTime monitoringDate;

    // ========== 气体监测 ==========
    private Double gasConcentration;      // 瓦斯浓度(%)
    private Double coConcentration;       // 一氧化碳浓度(ppm)
    private Double oxygenConcentration;  // 氧气浓度(%)
    private Double co2Concentration;      // 二氧化碳浓度(%)
    private Double h2sConcentration;     // 硫化氢浓度(ppm)

    // ========== 环境监测 ==========
    private Double temperature;          // 温度(°C)
    private Double humidity;             // 湿度(%)
    private Double pressure;              // 压力(MPa)

    // ========== 通风监测 ==========
    private Double ventilationRate;     // 通风率
    private Double windSpeed;            // 风速(m/s)
    private Double windPressure;         // 风压(Pa)
    private Integer fanStatus;           // 风机状态：0-停止，1-运行，2-故障

    // ========== 火灾监测 ==========
    private Double smokeConcentration;   // 烟雾浓度(%)

    // ========== 顶板与冲击地压监测 ==========
    private Double roofDisplacement;     // 顶板离层值(mm)
    private Double anchorStress;          // 锚杆应力(MPa)
    private Integer microseismicCount;   // 微震事件数

    // ========== 水害监测 ==========
    private Double waterInflow;          // 涌水量(m³/h)
    private Double waterLevel;           // 水仓水位(m)

    // ========== 设备安全监测 ==========
    private Double shearerCurrent;       // 采煤机电流(A)
    private Double shearerTemperature;   // 采煤机温度(°C)
    private Integer conveyorStatus;      // 输送带状态：0-正常，1-跑偏，2-打滑
    private Double winchSpeed;           // 提升机速度(m/s)
    private Double voltage;              // 电压(V)
    private Double electricCurrent;      // 电流(A)

    // ========== 其他 ==========
    private Double dustConcentration;    // 粉尘浓度
    private Integer isNormal;             // 是否正常
    private String notes;                 // 备注

    private Long coalMineId;
    
    // ========== 预警等级字段 ==========
    // 预警等级：1-绿色(正常), 2-蓝色(轻度异常), 3-黄色(中度危险), 4-橙色(高度危险), 5-红色(极度危险)
    private Integer warningLevel;
    
    // 异常分数 (0-1)
    private Double anomalyScore;
    
    // 预警描述
    private String warningDesc;

    @TableField(exist = false)
    private String coalMineName;
}

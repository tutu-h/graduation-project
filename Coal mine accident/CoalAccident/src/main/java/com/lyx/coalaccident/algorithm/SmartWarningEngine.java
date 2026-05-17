package com.lyx.coalaccident.algorithm;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 智能预警分析引擎
 * 使用统计分析算法进行风险评估和趋势预测
 */
@Slf4j
@Component
public class SmartWarningEngine {

    // 存储历史数据用于分析（滑动窗口）
    private final Map<Long, List<MonitoringRecord>> dataWindow = new HashMap<>();
    private static final int WINDOW_SIZE = 20; // 窗口大小

    // 风险评估阈值配置 - 气体监测
    private static final double GAS_THRESHOLD_HIGH = 1.5;
    private static final double GAS_THRESHOLD_MEDIUM = 1.0;
    private static final double CO_THRESHOLD_HIGH = 50.0;
    private static final double CO_THRESHOLD_MEDIUM = 25.0;
    private static final double OXYGEN_LOW = 16.0;
    private static final double OXYGEN_CRITICAL = 14.0;
    private static final double CO2_THRESHOLD_HIGH = 2.0;
    private static final double H2S_THRESHOLD_HIGH = 10.0;
    private static final double H2S_THRESHOLD_MEDIUM = 6.0;

    // 环境监测
    private static final double TEMP_THRESHOLD_HIGH = 45.0;
    private static final double TEMP_THRESHOLD_MEDIUM = 38.0;
    private static final double HUMIDITY_LOW = 30.0;
    private static final double HUMIDITY_HIGH = 85.0;

    // 通风监测
    private static final double VENT_THRESHOLD_LOW = 4.0;
    private static final double VENT_THRESHOLD_MEDIUM = 6.0;
    private static final double WIND_SPEED_LOW = 0.5;
    private static final double WIND_SPEED_HIGH = 8.0;

    // 火灾监测
    private static final double SMOKE_THRESHOLD_HIGH = 50.0;
    private static final double SMOKE_THRESHOLD_MEDIUM = 30.0;

    // 顶板监测
    private static final double ROOF_THRESHOLD_HIGH = 50.0;
    private static final double ROOF_THRESHOLD_MEDIUM = 30.0;
    private static final double ANCHOR_THRESHOLD_HIGH = 250.0;
    private static final double ANCHOR_THRESHOLD_MEDIUM = 200.0;
    private static final double MICROSEISMIC_THRESHOLD_HIGH = 5.0;

    // 水害监测
    private static final double WATER_INFLOW_HIGH = 500.0;
    private static final double WATER_INFLOW_MEDIUM = 300.0;
    private static final double WATER_LEVEL_HIGH = 8.0;
    private static final double WATER_LEVEL_MEDIUM = 6.0;

    // 设备监测
    private static final double SHEARER_TEMP_HIGH = 80.0;
    private static final double SHEARER_TEMP_MEDIUM = 65.0;
    private static final double VOLTAGE_LOW = 340.0;
    private static final double VOLTAGE_HIGH = 420.0;
    private static final double CURRENT_HIGH = 400.0;
    private static final double CURRENT_MEDIUM = 350.0;

    /**
     * 分析单条监测数据，返回智能预警结果
     */
    public WarningAnalysis analyze(MonitoringRecord record) {
        WarningAnalysis analysis = new WarningAnalysis();
        analysis.setTimestamp(record.getTimestamp());
        analysis.setCoalMineId(record.getCoalMineId());

        // 1. 实时风险评估
        analysis.setCurrentRiskLevel(calculateCurrentRisk(record));

        // 2. 获取历史数据进行分析
        List<MonitoringRecord> history = dataWindow.computeIfAbsent(
            record.getCoalMineId(), k -> new ArrayList<>());

        if (history.size() >= 5) {
            // 3. 趋势预测
            analysis.setTrendPrediction(predictTrend(history, record));

            // 4. 异常检测
            analysis.setAnomalyScore(detectAnomaly(history, record));

            // 5. 综合风险评估
            analysis.setComprehensiveRiskScore(calculateComprehensiveRisk(history, record));
        } else {
            analysis.setTrendPrediction("数据不足");
            analysis.setAnomalyScore(0.0);
            analysis.setComprehensiveRiskScore(analysis.getCurrentRiskLevel() * 10.0);
        }

        // 6. 生成预警建议
        analysis.setSuggestions(generateSuggestions(record, analysis));

        // 更新历史数据窗口
        history.add(record);
        if (history.size() > WINDOW_SIZE) {
            history.remove(0);
        }

        return analysis;
    }

    /**
     * 预测异常分数（0-1），用于与其他方法对比
     * 基于Z-Score统计方法，分数越高越异常
     */
    public double predictAnomalyScore(MonitoringRecord record) {
        Long coalMineId = record.getCoalMineId() != null ? record.getCoalMineId() : 1L;
        List<MonitoringRecord> history = dataWindow.computeIfAbsent(coalMineId, k -> new ArrayList<>());

        if (history.size() < 5) {
            // 历史数据不足，仅用当前风险评分
            return calculateCurrentRisk(record) / 100.0;
        }

        // Z-Score异常检测
        double zScore = detectAnomaly(history, record);
        // 归一化到0-1（原Z-Score范围0-100）
        double normalizedZScore = Math.min(zScore / 100.0, 1.0);

        // 结合当前风险评分（40%）+ Z-Score（60%）
        double currentRisk = calculateCurrentRisk(record) / 100.0;
        return currentRisk * 0.4 + normalizedZScore * 0.6;
    }

    /**
     * 喂入历史数据到滑动窗口（用于评估/流式处理）
     */
    public void feedHistory(MonitoringRecord record) {
        Long coalMineId = record.getCoalMineId() != null ? record.getCoalMineId() : 1L;
        List<MonitoringRecord> history = dataWindow.computeIfAbsent(coalMineId, k -> new ArrayList<>());
        history.add(record);
        if (history.size() > WINDOW_SIZE) {
            history.remove(0);
        }
    }

    /**
     * 清空历史数据窗口
     */
    public void clearHistory() {
        dataWindow.clear();
    }

    /**
     * 计算当前风险等级（0-100）
     */
    private int calculateCurrentRisk(MonitoringRecord record) {
        int riskScore = 0;

        // ============ 气体监测评分 ============
        // 瓦斯评分
        if (record.getGasConcentration() != null) {
            if (record.getGasConcentration() >= GAS_THRESHOLD_HIGH) {
                riskScore += 35;
            } else if (record.getGasConcentration() >= GAS_THRESHOLD_MEDIUM) {
                riskScore += 20;
            } else if (record.getGasConcentration() >= 0.5) {
                riskScore += 10;
            }
        }

        // 一氧化碳评分
        if (record.getCoConcentration() != null) {
            if (record.getCoConcentration() >= CO_THRESHOLD_HIGH) {
                riskScore += 30;
            } else if (record.getCoConcentration() >= CO_THRESHOLD_MEDIUM) {
                riskScore += 15;
            } else if (record.getCoConcentration() >= 10) {
                riskScore += 5;
            }
        }

        // 氧气评分（低氧危险）
        if (record.getOxygenConcentration() != null) {
            if (record.getOxygenConcentration() <= OXYGEN_CRITICAL) {
                riskScore += 35;
            } else if (record.getOxygenConcentration() <= OXYGEN_LOW) {
                riskScore += 20;
            }
        }

        // 二氧化碳评分
        if (record.getCo2Concentration() != null) {
            if (record.getCo2Concentration() >= CO2_THRESHOLD_HIGH) {
                riskScore += 25;
            } else if (record.getCo2Concentration() >= 1.0) {
                riskScore += 10;
            }
        }

        // 硫化氢评分
        if (record.getH2sConcentration() != null) {
            if (record.getH2sConcentration() >= H2S_THRESHOLD_HIGH) {
                riskScore += 30;
            } else if (record.getH2sConcentration() >= H2S_THRESHOLD_MEDIUM) {
                riskScore += 15;
            }
        }

        // ============ 环境监测评分 ============
        // 温度评分
        if (record.getTemperature() != null) {
            if (record.getTemperature() >= TEMP_THRESHOLD_HIGH) {
                riskScore += 20;
            } else if (record.getTemperature() >= TEMP_THRESHOLD_MEDIUM) {
                riskScore += 10;
            }
        }

        // 湿度评分
        if (record.getHumidity() != null) {
            if (record.getHumidity() < HUMIDITY_LOW || record.getHumidity() > HUMIDITY_HIGH) {
                riskScore += 5;
            }
        }

        // ============ 通风监测评分 ============
        // 通风率评分
        if (record.getVentilationRate() != null) {
            if (record.getVentilationRate() < VENT_THRESHOLD_LOW) {
                riskScore += 20;
            } else if (record.getVentilationRate() < VENT_THRESHOLD_MEDIUM) {
                riskScore += 10;
            }
        }

        // 风速评分
        if (record.getWindSpeed() != null) {
            if (record.getWindSpeed() < WIND_SPEED_LOW || record.getWindSpeed() > WIND_SPEED_HIGH) {
                riskScore += 10;
            }
        }

        // 风机状态评分
        if (record.getFanStatus() != null) {
            if (record.getFanStatus() == 2) { // 故障
                riskScore += 25;
            } else if (record.getFanStatus() == 0) { // 停止
                riskScore += 15;
            }
        }

        // ============ 火灾监测评分 ============
        if (record.getSmokeConcentration() != null) {
            if (record.getSmokeConcentration() >= SMOKE_THRESHOLD_HIGH) {
                riskScore += 30;
            } else if (record.getSmokeConcentration() >= SMOKE_THRESHOLD_MEDIUM) {
                riskScore += 15;
            }
        }

        // ============ 顶板监测评分 ============
        if (record.getRoofDisplacement() != null) {
            if (record.getRoofDisplacement() >= ROOF_THRESHOLD_HIGH) {
                riskScore += 25;
            } else if (record.getRoofDisplacement() >= ROOF_THRESHOLD_MEDIUM) {
                riskScore += 12;
            }
        }

        if (record.getAnchorStress() != null) {
            if (record.getAnchorStress() >= ANCHOR_THRESHOLD_HIGH) {
                riskScore += 20;
            } else if (record.getAnchorStress() >= ANCHOR_THRESHOLD_MEDIUM) {
                riskScore += 10;
            }
        }

        if (record.getMicroseismicCount() != null) {
            if (record.getMicroseismicCount() >= MICROSEISMIC_THRESHOLD_HIGH) {
                riskScore += 15;
            }
        }

        // ============ 水害监测评分 ============
        if (record.getWaterInflow() != null) {
            if (record.getWaterInflow() >= WATER_INFLOW_HIGH) {
                riskScore += 25;
            } else if (record.getWaterInflow() >= WATER_INFLOW_MEDIUM) {
                riskScore += 12;
            }
        }

        if (record.getWaterLevel() != null) {
            if (record.getWaterLevel() >= WATER_LEVEL_HIGH) {
                riskScore += 20;
            } else if (record.getWaterLevel() >= WATER_LEVEL_MEDIUM) {
                riskScore += 10;
            }
        }

        // ============ 设备监测评分 ============
        if (record.getShearerTemperature() != null) {
            if (record.getShearerTemperature() >= SHEARER_TEMP_HIGH) {
                riskScore += 15;
            } else if (record.getShearerTemperature() >= SHEARER_TEMP_MEDIUM) {
                riskScore += 8;
            }
        }

        // 输送带异常
        if (record.getConveyorStatus() != null && record.getConveyorStatus() != 0) {
            riskScore += 10;
        }

        // 电压异常
        if (record.getVoltage() != null) {
            if (record.getVoltage() < VOLTAGE_LOW || record.getVoltage() > VOLTAGE_HIGH) {
                riskScore += 15;
            }
        }

        // 电流异常
        if (record.getElectricCurrent() != null) {
            if (record.getElectricCurrent() >= CURRENT_HIGH) {
                riskScore += 15;
            } else if (record.getElectricCurrent() >= CURRENT_MEDIUM) {
                riskScore += 8;
            }
        }

        return Math.min(riskScore, 100);
    }

    /**
     * 预测趋势（基于简单线性回归）
     */
    private String predictTrend(List<MonitoringRecord> history, MonitoringRecord current) {
        // 预测瓦斯趋势
        double[] gasValues = history.stream()
            .filter(r -> r.getGasConcentration() != null)
            .mapToDouble(MonitoringRecord::getGasConcentration).toArray();
        double gasSlope = calculateSlope(gasValues);

        // 预测一氧化碳趋势
        double[] coValues = history.stream()
            .filter(r -> r.getCoConcentration() != null)
            .mapToDouble(MonitoringRecord::getCoConcentration).toArray();
        double coSlope = calculateSlope(coValues);

        // 预测温度趋势
        double[] tempValues = history.stream()
            .filter(r -> r.getTemperature() != null)
            .mapToDouble(MonitoringRecord::getTemperature).toArray();
        double tempSlope = calculateSlope(tempValues);

        // 预测通风趋势
        double[] ventValues = history.stream()
            .filter(r -> r.getVentilationRate() != null)
            .mapToDouble(MonitoringRecord::getVentilationRate).toArray();
        double ventSlope = calculateSlope(ventValues);

        // 综合判断
        int riseCount = 0;
        if (gasSlope > 0.02) riseCount++;
        if (coSlope > 0.5) riseCount++;
        if (tempSlope > 0.1) riseCount++;

        if (ventSlope < -0.1) riseCount++; // 通风下降也是危险信号

        if (riseCount >= 3) {
            return "快速上升";
        } else if (riseCount >= 1) {
            return "上升";
        } else if (gasSlope < -0.05 || coSlope < -1 || tempSlope < -0.2) {
            return "下降";
        }
        return "平稳";
    }

    /**
     * 计算斜率（用于趋势判断）
     */
    private double calculateSlope(double[] values) {
        if (values.length < 2) return 0;

        int n = values.length;
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0;

        for (int i = 0; i < n; i++) {
            sumX += i;
            sumY += values[i];
            sumXY += i * values[i];
            sumX2 += i * i;
        }

        double denominator = n * sumX2 - sumX * sumX;
        if (Math.abs(denominator) < 0.0001) return 0;

        return (n * sumXY - sumX * sumY) / denominator;
    }

    /**
     * 异常检测（基于统计方法：Z-Score）
     */
    private double detectAnomaly(List<MonitoringRecord> history, MonitoringRecord current) {
        double totalZScore = 0;
        int count = 0;

        // 瓦斯Z-Score
        if (current.getGasConcentration() != null) {
            double[] values = history.stream()
                .filter(r -> r.getGasConcentration() != null)
                .mapToDouble(MonitoringRecord::getGasConcentration).toArray();
            totalZScore += Math.abs(calculateZScore(current.getGasConcentration(), values));
            count++;
        }

        // 一氧化碳Z-Score
        if (current.getCoConcentration() != null) {
            double[] values = history.stream()
                .filter(r -> r.getCoConcentration() != null)
                .mapToDouble(MonitoringRecord::getCoConcentration).toArray();
            totalZScore += Math.abs(calculateZScore(current.getCoConcentration(), values));
            count++;
        }

        // 温度Z-Score
        if (current.getTemperature() != null) {
            double[] values = history.stream()
                .filter(r -> r.getTemperature() != null)
                .mapToDouble(MonitoringRecord::getTemperature).toArray();
            totalZScore += Math.abs(calculateZScore(current.getTemperature(), values));
            count++;
        }

        // 通风Z-Score
        if (current.getVentilationRate() != null) {
            double[] values = history.stream()
                .filter(r -> r.getVentilationRate() != null)
                .mapToDouble(MonitoringRecord::getVentilationRate).toArray();
            totalZScore += Math.abs(calculateZScore(current.getVentilationRate(), values));
            count++;
        }

        // 顶板位移Z-Score
        if (current.getRoofDisplacement() != null) {
            double[] values = history.stream()
                .filter(r -> r.getRoofDisplacement() != null)
                .mapToDouble(MonitoringRecord::getRoofDisplacement).toArray();
            totalZScore += Math.abs(calculateZScore(current.getRoofDisplacement(), values));
            count++;
        }

        // 涌水量Z-Score
        if (current.getWaterInflow() != null) {
            double[] values = history.stream()
                .filter(r -> r.getWaterInflow() != null)
                .mapToDouble(MonitoringRecord::getWaterInflow).toArray();
            totalZScore += Math.abs(calculateZScore(current.getWaterInflow(), values));
            count++;
        }

        return count > 0 ? Math.min(totalZScore / count * 10, 100) : 0;
    }

    private double calculateZScore(double value, double[] history) {
        if (history.length == 0) return 0;

        double mean = Arrays.stream(history).average().orElse(0);
        double std = Arrays.stream(history).map(v -> Math.pow(v - mean, 2))
                .sum() / history.length;
        std = Math.sqrt(std);

        if (std < 0.0001) return 0;
        return (value - mean) / std;
    }

    /**
     * 计算综合风险得分
     */
    private double calculateComprehensiveRisk(List<MonitoringRecord> history, MonitoringRecord current) {
        // 当前风险
        double currentRisk = calculateCurrentRisk(current) * 0.4;

        // 趋势风险
        double trendRisk = 0;
        String trend = predictTrend(history, current);
        if ("快速上升".equals(trend)) {
            trendRisk = 30;
        } else if ("上升".equals(trend)) {
            trendRisk = 15;
        }

        // 异常风险
        double anomalyScore = detectAnomaly(history, current);
        double anomalyRisk = Math.min(anomalyScore * 0.3, 30);

        return currentRisk + trendRisk + anomalyRisk;
    }

    /**
     * 生成预警建议
     */
    private List<String> generateSuggestions(MonitoringRecord record, WarningAnalysis analysis) {
        List<String> suggestions = new ArrayList<>();

        int riskLevel = analysis.getCurrentRiskLevel();
        String trend = analysis.getTrendPrediction();

        if (riskLevel >= 70) {
            suggestions.add("⚠️ 立即启动应急预案");
            suggestions.add("🚨 通知所有井下人员紧急撤离");
            suggestions.add("📢 报告相关部门");
        } else if (riskLevel >= 40) {
            // 气体相关建议
            if (record.getGasConcentration() != null && record.getGasConcentration() >= GAS_THRESHOLD_MEDIUM) {
                suggestions.add("💨 加强通风，降低瓦斯浓度");
            }
            if (record.getCoConcentration() != null && record.getCoConcentration() >= CO_THRESHOLD_MEDIUM) {
                suggestions.add("☣️ 一氧化碳浓度偏高，检查是否存在燃烧或泄漏");
            }
            if (record.getOxygenConcentration() != null && record.getOxygenConcentration() <= OXYGEN_LOW) {
                suggestions.add("😤 氧气浓度偏低，加强通风");
            }
            if (record.getH2sConcentration() != null && record.getH2sConcentration() >= H2S_THRESHOLD_MEDIUM) {
                suggestions.add("🥚 硫化氢浓度偏高，立即检查");
            }

            // 环境建议
            if (record.getTemperature() != null && record.getTemperature() >= TEMP_THRESHOLD_MEDIUM) {
                suggestions.add("🌡️ 检查降温设备运行状态");
            }

            // 通风建议
            if (record.getVentilationRate() != null && record.getVentilationRate() < VENT_THRESHOLD_MEDIUM) {
                suggestions.add("💨 通风不足，增加通风量");
            }
            if (record.getFanStatus() != null && record.getFanStatus() != 1) {
                suggestions.add("🔧 检查风机运行状态");
            }

            // 火灾建议
            if (record.getSmokeConcentration() != null && record.getSmokeConcentration() >= SMOKE_THRESHOLD_MEDIUM) {
                suggestions.add("🔥 检测到烟雾，可能存在火情");
            }

            // 顶板建议
            if (record.getRoofDisplacement() != null && record.getRoofDisplacement() >= ROOF_THRESHOLD_MEDIUM) {
                suggestions.add("🏗️ 顶板位移超限，加强支护");
            }
            if (record.getMicroseismicCount() != null && record.getMicroseismicCount() >= MICROSEISMIC_THRESHOLD_HIGH) {
                suggestions.add("📉 微震事件频繁，注意冲击地压");
            }

            // 水害建议
            if (record.getWaterInflow() != null && record.getWaterInflow() >= WATER_INFLOW_MEDIUM) {
                suggestions.add("💧 涌水量增大，加强排水");
            }

            // 设备建议
            if (record.getShearerTemperature() != null && record.getShearerTemperature() >= SHEARER_TEMP_MEDIUM) {
                suggestions.add("🔌 采煤机温度偏高，检查冷却系统");
            }
            if (record.getConveyorStatus() != null && record.getConveyorStatus() != 0) {
                suggestions.add("⚙️ 输送带异常，检查设备");
            }

            if ("上升".equals(trend) || "快速上升".equals(trend)) {
                suggestions.add("📈 数据呈上升趋势，建议加强监控");
            }
            suggestions.add("👀 增加巡检频次");
        } else {
            suggestions.add("✅ 系统运行正常");
            if ("平稳".equals(trend)) {
                suggestions.add("📊 继续保持常规监测");
            }
        }

        return suggestions;
    }

    // 内部类：监测数据记录（包含所有字段）
    @Data
    public static class MonitoringRecord {
        private Long coalMineId;
        private String timestamp;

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

        // 顶板监测
        private Double roofDisplacement;
        private Double anchorStress;
        private Integer microseismicCount;

        // 水害监测
        private Double waterInflow;
        private Double waterLevel;

        // 设备监测
        private Double shearerCurrent;
        private Double shearerTemperature;
        private Integer conveyorStatus;
        private Double winchSpeed;
        private Double voltage;
        private Double electricCurrent;
    }

    // 内部类：预警分析结果
    @Data
    public static class WarningAnalysis {
        private String timestamp;
        private Long coalMineId;
        private int currentRiskLevel;          // 当前风险等级 0-100
        private String trendPrediction;         // 趋势预测
        private double anomalyScore;            // 异常分数
        private double comprehensiveRiskScore;  // 综合风险评分
        private List<String> suggestions;       // 预警建议
    }
}
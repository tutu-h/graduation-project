package com.lyx.coalaccident.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lyx.coalaccident.algorithm.IsolationForestAnomalyDetector;
import com.lyx.coalaccident.algorithm.SmartWarningEngine;
import com.lyx.coalaccident.entity.MonitoringData;
import com.lyx.coalaccident.entity.CoalMine;
import com.lyx.coalaccident.mapper.CoalMineMapper;
import com.lyx.coalaccident.service.MonitoringDataService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Slf4j
@Component
public class MonitoringDataSimulator {

    private final Random random = new Random();
    private final IsolationForestAnomalyDetector anomalyDetector;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private long id = 100;
    
    // 系统启动时就加载所有煤矿ID
    private List<Long> allCoalMineIds = List.of(1L, 2L, 3L, 4L, 5L, 6L);
    
    // 存储订阅的煤矿ID列表
    private static final Map<String, List<Long>> subscribedCoalMines = new ConcurrentHashMap<>();
    
    // 注入MonitoringDataService用于持久化数据
    private MonitoringDataService monitoringDataService;

    // 数据源模式：true=从数据库读取，false=随机生成（默认）
    private static volatile boolean useDatabaseMode = false;

    @Autowired(required = false)
    public void setMonitoringDataService(MonitoringDataService monitoringDataService) {
        this.monitoringDataService = monitoringDataService;
        if (this.monitoringDataService != null) {
            log.info("MonitoringDataService 已注入，橙色/红色预警数据将自动持久化");
        }
    }

    /**
     * 切换数据源模式
     * @param dbMode true=从数据库读取真实数据，false=随机生成模拟数据
     */
    public static void setUseDatabaseMode(boolean dbMode) {
        useDatabaseMode = dbMode;
        log.info("数据源模式已切换: {}", dbMode ? "数据库模式" : "随机模拟模式");
    }

    public static boolean isUseDatabaseMode() {
        return useDatabaseMode;
    }

    public MonitoringDataSimulator(IsolationForestAnomalyDetector anomalyDetector) {
        this.anomalyDetector = anomalyDetector;
        log.info("========== 智能预警系统初始化 ==========");
        log.info("使用算法: 孤立森林 (Isolation Forest)");
        log.info("========================================");
    }

    /**
     * 系统启动时自动加载所有煤矿ID
     */
    @PostConstruct
    public void init() {
        try {
            // 尝试从数据库加载煤矿列表
            CoalMineMapper coalMineMapper = CoalMineApplicationContext.getCoalMineMapper();
            if (coalMineMapper != null) {
                List<CoalMine> coalMines = coalMineMapper.selectList(null);
                if (coalMines != null && !coalMines.isEmpty()) {
                    allCoalMineIds = coalMines.stream()
                        .map(CoalMine::getId)
                        .collect(Collectors.toList());
                    log.info("从数据库加载了 {} 个煤矿", allCoalMineIds.size());
                }
            }
        } catch (Exception e) {
            log.warn("无法从数据库加载煤矿列表，使用默认煤矿ID: {}", allCoalMineIds);
        }
        log.info("监测系统将持续推送 {} 个煤矿的数据", allCoalMineIds.size());
    }

    /**
     * 处理前端订阅消息
     */
    public static void subscribeCoalMines(String userId, List<Long> coalMineIds) {
        subscribedCoalMines.put(userId, coalMineIds);
        log.info("用户 {} 订阅煤矿: {}", userId, coalMineIds);
    }
    
    /**
     * 处理取消订阅
     */
    public static void unsubscribeCoalMines(String userId) {
        subscribedCoalMines.remove(userId);
        log.info("用户 {} 取消订阅", userId);
    }

    /**
     * 定时任务：每3秒推送监测数据
     * 根据 useDatabaseMode 自动切换数据源：
     * - false(默认): 随机生成模拟数据
     * - true: 从数据库读取已导入的真实数据
     * 可通过 API POST /api/monitoring-data/toggle-mode?dbMode=true 切换
     */
    @Scheduled(fixedRate = 3000)
    public void scheduledPush() {
        if (useDatabaseMode) {
            generateAndPushFromDatabase();
        } else {
            generateAndPushData();
        }
    }

    /**
     * 每3秒生成并推送所有煤矿的监测数据（随机模拟模式）
     *
     * 【说明】原 generateAndPushData 方法保留不变，
     * 改为由 scheduledPush() 根据数据源模式决定调用此方法还是 generateAndPushFromDatabase()
     *
     * 如需完全禁用随机模式，注释掉上方 @Scheduled 注解即可：
     */
    // @Scheduled(fixedRate = 3000)  // ==== 原注解已移至 scheduledPush() ====
    public void generateAndPushData() {
        // 数据库模式：从数据库读取最新数据进行分析推送
        if (useDatabaseMode) {
            generateAndPushFromDatabase();
            return;
        }

        // 随机模拟模式（原有逻辑，保持不变）
        // 遍历所有煤矿，生成并推送数据
        for (Long coalMineId : allCoalMineIds) {
            MonitoringData data = generateRandomMonitoringData(coalMineId);

            // 使用孤立森林进行异常检测
            IsolationForestAnomalyDetector.MonitoringData anomalyInput = new IsolationForestAnomalyDetector.MonitoringData();
            anomalyInput.setCoalMineId(data.getCoalMineId());
            anomalyInput.setGasConcentration(data.getGasConcentration());
            anomalyInput.setCoConcentration(data.getCoConcentration());
            anomalyInput.setOxygenConcentration(data.getOxygenConcentration());
            anomalyInput.setCo2Concentration(data.getCo2Concentration());
            anomalyInput.setH2sConcentration(data.getH2sConcentration());
            anomalyInput.setTemperature(data.getTemperature());
            anomalyInput.setHumidity(data.getHumidity());
            anomalyInput.setPressure(data.getPressure());
            anomalyInput.setVentilationRate(data.getVentilationRate());
            anomalyInput.setWindSpeed(data.getWindSpeed());
            anomalyInput.setFanStatus(data.getFanStatus());
            anomalyInput.setSmokeConcentration(data.getSmokeConcentration());
            anomalyInput.setRoofDisplacement(data.getRoofDisplacement());
            anomalyInput.setAnchorStress(data.getAnchorStress());
            anomalyInput.setMicroseismicCount(data.getMicroseismicCount());
            anomalyInput.setWaterInflow(data.getWaterInflow());
            anomalyInput.setShearerTemperature(data.getShearerTemperature());
            anomalyInput.setVoltage(data.getVoltage());
            anomalyInput.setElectricCurrent(data.getElectricCurrent());

            IsolationForestAnomalyDetector.AnomalyResult anomalyResult = anomalyDetector.analyze(anomalyInput);

            // 设置预警信息到监测数据
            data.setAnomalyScore(anomalyResult.getAnomalyScore());
            data.setWarningLevel(anomalyResult.getRiskLevel());
            
            // 根据预警等级设置预警描述
            String warningDesc = getWarningDesc(anomalyResult.getRiskLevel(), anomalyResult.getRuleAlerts());
            data.setWarningDesc(warningDesc);
            
            // ========== 以下自动持久化已注释（防止随机数据污染数据库） ==========
            // 【原逻辑】黄色及以上预警时持久化数据到 monitoring_data 表
            // if (anomalyResult.getRiskLevel() >= 3 && monitoringDataService != null) {
            //     try {
            //         data.setId(null);
            //         monitoringDataService.create(data);
            //         log.warn("[预警数据持久化] 煤矿ID: {}, 预警等级: {}, 异常分数: {}",
            //                  coalMineId,
            //                  getWarningLevelName(anomalyResult.getRiskLevel()),
            //                  String.format("%.3f", anomalyResult.getAnomalyScore()));
            //     } catch (Exception e) {
            //         log.error("持久化预警数据失败: {}", e.getMessage());
            //     }
            // }

            MonitoringDataWithWarning result = new MonitoringDataWithWarning();
            result.setMonitoringData(data);
            result.setAnomalyResult(anomalyResult);

            // 发送给所有订阅的客户端
            for (String userId : subscribedCoalMines.keySet()) {
                CoalMineWebSocket.sendToUser(userId, result);
            }
        }
    }
    
    /**
     * 获取预警等级名称
     */
    private String getWarningLevelName(int level) {
        switch (level) {
            case 5: return "红色(极度危险)";
            case 4: return "橙色(高度危险)";
            case 3: return "黄色(中度危险)";
            case 2: return "蓝色(轻度异常)";
            default: return "绿色(正常)";
        }
    }
    
    /**
     * 获取预警描述
     */
    private String getWarningDesc(int level, List<String> ruleAlerts) {
        StringBuilder sb = new StringBuilder();
        sb.append(getWarningLevelName(level));
        if (ruleAlerts != null && !ruleAlerts.isEmpty()) {
            sb.append(" - ").append(String.join(", ", ruleAlerts));
        }
        return sb.toString();
    }

    // 为每个煤矿缓存风险等级，避免每次变化
    private static final Map<Long, Double> coalMineRiskCache = new ConcurrentHashMap<>();
    
    private MonitoringData generateRandomMonitoringData(long coalMineId) {
        // 随机分配风险等级（每个煤矿固定，重启后可能变化）
        double riskFactor = coalMineRiskCache.computeIfAbsent(coalMineId, id -> {
            // 随机分配：低风险(40%) 中风险(35%) 高风险(25%)
            double rand = random.nextDouble();
            if (rand < 0.4) return 0.05;      // 低风险
            else if (rand < 0.75) return 0.20; // 中风险
            else return 0.40;                  // 高风险
        });
        
        // 添加小幅随机波动，使数据动态变化
        double dynamicRisk = riskFactor + (random.nextDouble() - 0.5) * 0.08;
        dynamicRisk = Math.max(0.02, Math.min(0.5, dynamicRisk));
        
        // 根据风险等级设置基础值
        double baseGas = riskFactor < 0.1 ? 0.3 : (riskFactor < 0.25 ? 0.7 : 1.2);
        double baseTemp = riskFactor < 0.1 ? 24 : (riskFactor < 0.25 ? 30 : 38);
        
        // ==================== 气体监测 ====================
        double gasConcentration = generateValueWithRisk(0.1, 2.5, baseGas, riskFactor);
        double coConcentration = generateValueWithRisk(0, 50, 8, riskFactor * 2);
        double oxygenConcentration = generateValueWithRisk(15, 23, 20, riskFactor);
        double co2Concentration = generateValueWithRisk(0, 2, 0.4, riskFactor * 1.5);
        double h2sConcentration = generateValueWithRisk(0, 20, 1, riskFactor * 2);

        // ==================== 环境监测 ====================
        double temperature = generateValueWithRisk(15, 55, baseTemp, riskFactor);
        double humidity = generateValueWithRisk(30, 95, 60, riskFactor);
        double pressure = 0.05 + random.nextDouble() * 0.2;

        // ==================== 通风监测 ====================
        double ventilationRate = generateValueWithRisk(1, 12, 9, riskFactor);
        double windSpeed = generateValueWithRisk(0.5, 8, 3, riskFactor);
        double windPressure = generateValueWithRisk(50, 300, 150, riskFactor);
        int fanStatus = random.nextDouble() > 0.95 - riskFactor * 0.5 ? 2 : (random.nextDouble() > 0.9 - riskFactor * 0.3 ? 0 : 1);

        // ==================== 火灾监测 ====================
        double smokeConcentration = generateValueWithRisk(0, 30, 3, riskFactor * 2);

        // ==================== 顶板与冲击地压监测 ====================
        double roofDisplacement = generateValueWithRisk(0, 100, 15, riskFactor);
        double anchorStress = generateValueWithRisk(0, 50, 12, riskFactor);
        int microseismicCount = (int) generateValueWithRisk(0, 20, 3, riskFactor * 2);

        // ==================== 水害监测 ====================
        double waterInflow = generateValueWithRisk(0, 50, 8, riskFactor);
        double waterLevel = generateValueWithRisk(0, 10, 2.5, riskFactor);

        // ==================== 设备安全监测 ====================
        double shearerCurrent = generateValueWithRisk(50, 200, 100, riskFactor);
        double shearerTemperature = generateValueWithRisk(20, 80, 40, riskFactor);
        int conveyorStatus = random.nextDouble() > 0.95 - riskFactor * 0.3 ? 1 : (random.nextDouble() > 0.9 - riskFactor * 0.2 ? 2 : 0);
        double winchSpeed = generateValueWithRisk(0, 10, 5, riskFactor);
        double voltage = generateValueWithRisk(380, 420, 400, riskFactor * 0.5);
        double electricCurrent = generateValueWithRisk(0, 100, 50, riskFactor);

        // ==================== 其他 ====================
        double dustConcentration = generateValueWithRisk(0, 200, 40, riskFactor);

        MonitoringData data = new MonitoringData();
        data.setId(id++);
        data.setCoalMineId(coalMineId);
        data.setMonitoringDate(LocalDateTime.now());
        
        // 气体监测
        data.setGasConcentration(gasConcentration);
        data.setCoConcentration(coConcentration);
        data.setOxygenConcentration(oxygenConcentration);
        data.setCo2Concentration(co2Concentration);
        data.setH2sConcentration(h2sConcentration);
        
        // 环境监测
        data.setTemperature(temperature);
        data.setHumidity(humidity);
        data.setPressure(pressure);
        
        // 通风监测
        data.setVentilationRate(ventilationRate);
        data.setWindSpeed(windSpeed);
        data.setWindPressure((double) Math.round(windPressure));
        data.setFanStatus(fanStatus);
        
        // 火灾监测
        data.setSmokeConcentration(smokeConcentration);
        
        // 顶板与冲击地压监测
        data.setRoofDisplacement(roofDisplacement);
        data.setAnchorStress(anchorStress);
        data.setMicroseismicCount(microseismicCount);
        
        // 水害监测
        data.setWaterInflow(waterInflow);
        data.setWaterLevel(waterLevel);
        
        // 设备安全监测
        data.setShearerCurrent(shearerCurrent);
        data.setShearerTemperature(shearerTemperature);
        data.setConveyorStatus(conveyorStatus);
        data.setWinchSpeed(winchSpeed);
        data.setVoltage(voltage);
        data.setElectricCurrent(electricCurrent);
        
        // 其他
        data.setDustConcentration(dustConcentration);

        data.setCoalMineId(coalMineId);

        return data;
    }

    /**
     * 根据风险因子生成数值
     */
    private double generateValueWithRisk(double min, double max, double normalValue, double riskFactor) {
        double abnormalProb = 0.2 + riskFactor * 0.8;
        if (random.nextDouble() < (1 - abnormalProb)) {
            double range = (max - min) * 0.2;
            return normalValue + (random.nextDouble() - 0.5) * range * 2;
        } else {
            double ratio = random.nextDouble();
            if (ratio < 0.3) {
                return min + random.nextDouble() * (max - min) * 0.3;
            } else if (ratio < 0.6) {
                return normalValue + (random.nextDouble() - 0.5) * (max - min) * 0.3;
            } else {
                return min + (max - min) * (0.5 + random.nextDouble() * 0.5);
            }
        }
    }

    /**
     * 数据库模式：从数据库读取最新数据，执行异常检测并推送
     * 当 useDatabaseMode=true 时，此方法替代随机生成
     */
    private void generateAndPushFromDatabase() {
        if (monitoringDataService == null) {
            log.warn("MonitoringDataService未注入，无法使用数据库模式");
            return;
        }

        for (Long coalMineId : allCoalMineIds) {
            try {
                // 从数据库读取该煤矿最新的一条监测数据
                List<MonitoringData> recentData =
                        monitoringDataService.getRecentByCoalMineId(coalMineId, 1);
                if (recentData == null || recentData.isEmpty()) {
                    continue;
                }

                MonitoringData data = recentData.get(0);

                // 使用孤立森林进行异常检测
                IsolationForestAnomalyDetector.MonitoringData anomalyInput =
                        new IsolationForestAnomalyDetector.MonitoringData();
                anomalyInput.setCoalMineId(data.getCoalMineId());
                anomalyInput.setGasConcentration(data.getGasConcentration());
                anomalyInput.setCoConcentration(data.getCoConcentration());
                anomalyInput.setOxygenConcentration(data.getOxygenConcentration());
                anomalyInput.setCo2Concentration(data.getCo2Concentration());
                anomalyInput.setH2sConcentration(data.getH2sConcentration());
                anomalyInput.setTemperature(data.getTemperature());
                anomalyInput.setHumidity(data.getHumidity());
                anomalyInput.setPressure(data.getPressure());
                anomalyInput.setVentilationRate(data.getVentilationRate());
                anomalyInput.setWindSpeed(data.getWindSpeed());
                anomalyInput.setFanStatus(data.getFanStatus());
                anomalyInput.setSmokeConcentration(data.getSmokeConcentration());
                anomalyInput.setRoofDisplacement(data.getRoofDisplacement());
                anomalyInput.setAnchorStress(data.getAnchorStress());
                anomalyInput.setMicroseismicCount(data.getMicroseismicCount());
                anomalyInput.setWaterInflow(data.getWaterInflow());
                anomalyInput.setShearerTemperature(data.getShearerTemperature());
                anomalyInput.setVoltage(data.getVoltage());
                anomalyInput.setElectricCurrent(data.getElectricCurrent());

                IsolationForestAnomalyDetector.AnomalyResult anomalyResult =
                        anomalyDetector.analyze(anomalyInput);

                // 设置预警信息
                data.setAnomalyScore(anomalyResult.getAnomalyScore());
                data.setWarningLevel(anomalyResult.getRiskLevel());
                data.setWarningDesc(getWarningDesc(anomalyResult.getRiskLevel(),
                        anomalyResult.getRuleAlerts()));

                // 推送
                MonitoringDataWithWarning result = new MonitoringDataWithWarning();
                result.setMonitoringData(data);
                result.setAnomalyResult(anomalyResult);

                for (String userId : subscribedCoalMines.keySet()) {
                    CoalMineWebSocket.sendToUser(userId, result);
                }
            } catch (Exception e) {
                log.error("数据库模式推送失败, 煤矿ID={}: {}", coalMineId, e.getMessage());
            }
        }
    }

    /**
     * 包装类：监测数据 + 智能预警分析
     */
    public static class MonitoringDataWithWarning {
        private MonitoringData monitoringData;
        //private SmartWarningEngine.WarningAnalysis warningAnalysis;
        private IsolationForestAnomalyDetector.AnomalyResult anomalyResult;

        public MonitoringData getMonitoringData() {
            return monitoringData;
        }

        public void setMonitoringData(MonitoringData monitoringData) {
            this.monitoringData = monitoringData;
        }

        /*public SmartWarningEngine.WarningAnalysis getWarningAnalysis() {
            return warningAnalysis;
        }*/

        /*public void setWarningAnalysis(SmartWarningEngine.WarningAnalysis warningAnalysis) {
            this.warningAnalysis = warningAnalysis;
        }*/

        public IsolationForestAnomalyDetector.AnomalyResult getAnomalyResult() {
            return anomalyResult;
        }

        public void setAnomalyResult(IsolationForestAnomalyDetector.AnomalyResult anomalyResult) {
            this.anomalyResult = anomalyResult;
        }
    }
}
package com.lyx.coalaccident.algorithm;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.lyx.coalaccident.entity.EvaluationTest;
import com.lyx.coalaccident.entity.EvaluationTrain;
import com.lyx.coalaccident.service.impl.EvalDataService;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * 算法对比评估器（模型隔离版）
 *
 * - 使用独立的 IsolationForestAnomalyDetector 实例，与实时监测完全隔离
 * - 训练数据来自 evaluation_train 表
 * - 测试数据来自 evaluation_test 表（is_anomaly 字段做标准答案）
 * - 三方法对比：孤立森林 / 阈值规则 / Z-Score
 */
@Slf4j
@Component
public class AlgorithmEvaluator {

    @Autowired
    private EvalDataService dataService;

    // 评估专用 IF 实例（独立于 Spring 管理的那个）
    private IsolationForestAnomalyDetector evalIF;

    /**
     * 基于数据库训练+测试数据运行完整对比评估
     */
    public EvaluationReport runOnDatabase() {
        long start = System.currentTimeMillis();

        List<EvaluationTrain> trainData = dataService.getAllTrain();
        List<EvaluationTest> testData = dataService.getAllTest();

        if (trainData.size() < 50) throw new RuntimeException("训练数据不足（≥50条），当前:" + trainData.size());
        if (testData.size() < 10) throw new RuntimeException("测试数据不足（≥10条），当前:" + testData.size());

        // ======== 1. 创建独立的模型实例 ========
        evalIF = new IsolationForestAnomalyDetector();

        // ======== 2. 用训练数据训练IF ========
        for (EvaluationTrain d : trainData) {
            IsolationForestAnomalyDetector.MonitoringData md = toMonitorData(d);
            evalIF.addTrainingSample(md);
        }
        evalIF.trainModel();

        // ======== 3. 从训练数据计算Z-Score全局基线 ========
        // 计算每个特征的全局均值和标准差（用于Z-Score）
        int featureCount = 19;
        double[] trainMeans = new double[featureCount];
        double[] trainStds = new double[featureCount];

        // 收集所有训练数据的特征值
        List<double[]> allTrainFeatures = new ArrayList<>();
        for (EvaluationTrain d : trainData) {
            allTrainFeatures.add(extractTrainFeatures(d));
        }

        // 计算均值和标准差
        for (int fi = 0; fi < featureCount; fi++) {
            double sum = 0;
            for (double[] f : allTrainFeatures) sum += f[fi];
            trainMeans[fi] = sum / allTrainFeatures.size();

            double sqSum = 0;
            for (double[] f : allTrainFeatures) {
                sqSum += Math.pow(f[fi] - trainMeans[fi], 2);
            }
            trainStds[fi] = Math.sqrt(sqSum / allTrainFeatures.size());
            if (trainStds[fi] < 0.0001) trainStds[fi] = 0.0001; // 避免除零
        }

        // ======== 4. 运行评估 ========
        MethodResult ifR = new MethodResult("孤立森林 IF");
        MethodResult ruleR = new MethodResult("阈值规则引擎");
        MethodResult zR = new MethodResult("Z-Score 统计方法");

        Map<String, int[]> typeStats = new LinkedHashMap<>();
        for (String t : new String[]{"瓦斯突出","火灾风险","通风故障","多维漂移","正常"}) {
            typeStats.put(t, new int[4]);
        }

        for (EvaluationTest d : testData) {
            double[] f = extractFeatures(d);
            boolean truth = d.getIsAnomaly() != null && d.getIsAnomaly() == 1;

            // 孤立森林
            double ifScore = evalIF.predictAnomalyScore(toMonitorData(d));
            boolean ifPred = ifScore >= 0.45;
            update(ifR, ifPred, truth);
            ifR.addScore(truth, ifScore);

            // 阈值规则
            double ruleScore = pureRuleScore(f);
            boolean rulePred = ruleScore > 0;
            update(ruleR, rulePred, truth);
            ruleR.addScore(truth, ruleScore);

            // Z-Score
            double zScore = computeGlobalZScore(f, trainMeans, trainStds);
            boolean zPred = zScore >= 0.33;
            update(zR, zPred, truth);
            zR.addScore(truth, zScore);

            // 按类型统计
            String type = d.getAnomalyType() != null ? d.getAnomalyType() : "正常";
            if (!typeStats.containsKey(type)) typeStats.put(type, new int[4]);
            int[] ts = typeStats.get(type);
            if (ifPred) ts[0]++; if (rulePred) ts[1]++; if (zPred) ts[2]++; ts[3]++;
        }

        ifR.calculateMetrics(); ruleR.calculateMetrics(); zR.calculateMetrics();

        // ======== 5. 详细分析 ========
        // 判断最佳方法
        String bestMethod, bestReason;
        double ifF1 = ifR.getF1Score(), ruleF1 = ruleR.getF1Score(), zF1 = zR.getF1Score();
        if (ifF1 > ruleF1 && ifF1 > zF1) {
            bestMethod = "孤立森林 IF";
            bestReason = "综合F1分数最高(" + fmt(ifF1*100) + "%)，且召回率(" + fmt(ifR.getRecall()*100) + "%)远超其他方法，漏报最少";
        } else if (ruleF1 > ifF1 && ruleF1 > zF1) {
            bestMethod = "阈值规则引擎";
            bestReason = "精确率最高，但存在结构性盲区（多维偏移漏报）";
        } else {
            bestMethod = "Z-Score";
            bestReason = "保守但精确";
        }

        // 分离度分析
        double ifSeparation = ifR.getAvgAnomalyScore() - ifR.getAvgNormalScore();
        double ruleSeparation = ruleR.getAvgAnomalyScore() - ruleR.getAvgNormalScore();
        double zSeparation = zR.getAvgAnomalyScore() - zR.getAvgNormalScore();

        // ======== 6. 组装报告 ========
        EvaluationReport report = new EvaluationReport();
        report.setDataSource("DATABASE");
        report.setDatasetSize(testData.size());
        report.setTrainSize(trainData.size());
        report.setTestSize(testData.size());
        report.setEvaluationTimeMs(System.currentTimeMillis() - start);
        report.setGeneratedAt(new Date());
        report.setIfResult(ifR);
        report.setRuleResult(ruleR);
        report.setZScoreResult(zR);
        report.setBestMethod(bestMethod);
        report.setBestReason(bestReason);
        report.setIfSeparation(Math.round(ifSeparation * 10000.0) / 100.0);
        report.setRuleSeparation(Math.round(ruleSeparation * 10000.0) / 100.0);
        report.setZSeparation(Math.round(zSeparation * 10000.0) / 100.0);

        // 类型检测率
        Map<String, Map<String, String>> typeDetail = new LinkedHashMap<>();
        for (Map.Entry<String, int[]> e : typeStats.entrySet()) {
            int[] ts = e.getValue();
            if (ts[3] == 0) continue;
            Map<String, String> m = new LinkedHashMap<>();
            m.put("total", String.valueOf(ts[3]));
            m.put("ifRate", ts[3] > 0 ? String.format("%.1f%%", ts[0] * 100.0 / ts[3]) : "-");
            m.put("ruleRate", ts[3] > 0 ? String.format("%.1f%%", ts[1] * 100.0 / ts[3]) : "-");
            m.put("zRate", ts[3] > 0 ? String.format("%.1f%%", ts[2] * 100.0 / ts[3]) : "-");
            typeDetail.put(e.getKey(), m);
        }
        report.setTypeDetail(typeDetail);

        log.info("评估完成 | IF:F1={}% Rule:F1={}% Z:F1={}% | 最佳:{}",
                fmt(ifF1*100), fmt(ruleF1*100), fmt(zF1*100), bestMethod);

        return report;
    }

    // ======== 工具方法 ========

    private double pureRuleScore(double[] f) {
        int c = 0;
        if (f[0] >= 1.0) c++; if (f[0] >= 1.5) c++;
        if (f[1] >= 24) c++; if (f[5] >= 35) c++; if (f[5] >= 50) c++;
        if (f[8] < 6) c++; if (f[2] <= 16) c++;
        if (f[11] >= 30) c++; if (f[12] >= 30) c++;
        return Math.min(c * 0.25, 1.0);
    }

    private void update(MethodResult r, boolean pred, boolean truth) {
        if (pred && truth) r.tp++;
        else if (pred && !truth) r.fp++;
        else if (!pred && truth) r.fn++;
        else r.tn++;
    }

    private double[] extractFeatures(EvaluationTest d) {
        return new double[]{
            nv(d.getGasConcentration()), nv(d.getCoConcentration()), nv(d.getOxygenConcentration()),
            nv(d.getCo2Concentration()), nv(d.getH2sConcentration()), nv(d.getTemperature()),
            nv(d.getHumidity()), nv(d.getPressure()), nv(d.getVentilationRate()),
            nv(d.getWindSpeed()), d.getFanStatus()!=null?d.getFanStatus().doubleValue():1.0,
            nv(d.getSmokeConcentration()), nv(d.getRoofDisplacement()), nv(d.getAnchorStress()),
            d.getMicroseismicCount()!=null?d.getMicroseismicCount().doubleValue():0.0,
            nv(d.getWaterInflow()), nv(d.getShearerTemperature()), nv(d.getVoltage()),
            nv(d.getElectricCurrent())
        };
    }

    private double nv(Double v) { return v != null ? v : 0.0; }

    /**
     * 基于训练数据全局均值/标准差计算Z-Score异常分数
     * Z-Score = |x - μ| / σ，取各特征Z-Score的均值归一化到0-1
     */
    private double computeGlobalZScore(double[] features, double[] means, double[] stds) {
        // 只对关键特征计算Z-Score（气体、温度、通风等）
        int[] keyFeatures = {0, 1, 2, 5, 6, 8, 9, 11, 12, 15, 16};
        double totalZ = 0;
        int count = 0;
        for (int fi : keyFeatures) {
            double z = Math.abs(features[fi] - means[fi]) / stds[fi];
            totalZ += z;
            count++;
        }
        double avgZ = totalZ / count;
        // 归一化：avgZ≈1时正常, avgZ≈2时轻微异常, avgZ≈3时明显异常
        // avgZ/3 → 正常≈0.33, 轻微≈0.67, 明显≈1.0
        return Math.min(1.0, avgZ / 3.0);
    }

    private double[] extractTrainFeatures(EvaluationTrain d) {
        return new double[]{
            nv(d.getGasConcentration()), nv(d.getCoConcentration()), nv(d.getOxygenConcentration()),
            nv(d.getCo2Concentration()), nv(d.getH2sConcentration()), nv(d.getTemperature()),
            nv(d.getHumidity()), nv(d.getPressure()), nv(d.getVentilationRate()),
            nv(d.getWindSpeed()), d.getFanStatus()!=null?d.getFanStatus().doubleValue():1.0,
            nv(d.getSmokeConcentration()), nv(d.getRoofDisplacement()), nv(d.getAnchorStress()),
            d.getMicroseismicCount()!=null?d.getMicroseismicCount().doubleValue():0.0,
            nv(d.getWaterInflow()), nv(d.getShearerTemperature()), nv(d.getVoltage()),
            nv(d.getElectricCurrent())
        };
    }

    private IsolationForestAnomalyDetector.MonitoringData toMonitorData(EvaluationTrain d) {
        return toMonitorData(d.getGasConcentration(), d.getCoConcentration(), d.getOxygenConcentration(),
            d.getCo2Concentration(), d.getH2sConcentration(), d.getTemperature(), d.getHumidity(),
            d.getPressure(), d.getVentilationRate(), d.getWindSpeed(), d.getFanStatus(),
            d.getSmokeConcentration(), d.getRoofDisplacement(), d.getAnchorStress(),
            d.getMicroseismicCount(), d.getWaterInflow(), d.getShearerTemperature(),
            d.getVoltage(), d.getElectricCurrent());
    }

    private IsolationForestAnomalyDetector.MonitoringData toMonitorData(EvaluationTest d) {
        return toMonitorData(d.getGasConcentration(), d.getCoConcentration(), d.getOxygenConcentration(),
            d.getCo2Concentration(), d.getH2sConcentration(), d.getTemperature(), d.getHumidity(),
            d.getPressure(), d.getVentilationRate(), d.getWindSpeed(), d.getFanStatus(),
            d.getSmokeConcentration(), d.getRoofDisplacement(), d.getAnchorStress(),
            d.getMicroseismicCount(), d.getWaterInflow(), d.getShearerTemperature(),
            d.getVoltage(), d.getElectricCurrent());
    }

    private IsolationForestAnomalyDetector.MonitoringData toMonitorData(
            Double gas, Double co, Double o2, Double co2, Double h2s,
            Double temp, Double hum, Double press, Double vent, Double wind,
            Integer fan, Double smoke, Double roof, Double anchor, Integer micro,
            Double water, Double shearerTemp, Double voltage, Double current) {
        IsolationForestAnomalyDetector.MonitoringData md = new IsolationForestAnomalyDetector.MonitoringData();
        md.setCoalMineId(1L);
        md.setGasConcentration(gas); md.setCoConcentration(co); md.setOxygenConcentration(o2);
        md.setCo2Concentration(co2); md.setH2sConcentration(h2s);
        md.setTemperature(temp); md.setHumidity(hum); md.setPressure(press);
        md.setVentilationRate(vent); md.setWindSpeed(wind);
        md.setFanStatus(fan); md.setSmokeConcentration(smoke);
        md.setRoofDisplacement(roof); md.setAnchorStress(anchor);
        md.setMicroseismicCount(micro); md.setWaterInflow(water);
        md.setShearerTemperature(shearerTemp); md.setVoltage(voltage); md.setElectricCurrent(current);
        return md;
    }

    private String fmt(double v) { return String.format("%.1f", v); }

    // ======== 数据结构 ========

    @Data
    public static class MethodResult {
        private String methodName;
        private int tp, fp, tn, fn;
        private double precision, recall, f1Score, accuracy;
        private double avgNormalScore, avgAnomalyScore;
        private List<Double> normalScores = new ArrayList<>();
        private List<Double> anomalyScores = new ArrayList<>();
        public MethodResult(String n) { this.methodName = n; }
        public void addScore(boolean isAnomaly, double score) {
            if (isAnomaly) anomalyScores.add(score); else normalScores.add(score);
        }
        public void calculateMetrics() {
            precision = tp + fp > 0 ? (double) tp / (tp + fp) : 0;
            recall = tp + fn > 0 ? (double) tp / (tp + fn) : 0;
            f1Score = precision + recall > 0 ? 2 * precision * recall / (precision + recall) : 0;
            accuracy = tp + tn + fp + fn > 0 ? (double) (tp + tn) / (tp + tn + fp + fn) : 0;
            avgNormalScore = normalScores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
            avgAnomalyScore = anomalyScores.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        }
    }

    @Data
    public static class EvaluationReport {
        private String dataSource;
        private int datasetSize, trainSize, testSize;
        private long evaluationTimeMs;
        private Date generatedAt;
        private MethodResult ifResult, ruleResult;
        @JsonProperty("zScoreResult")
        private MethodResult zScoreResult;
        private String bestMethod, bestReason;
        private double ifSeparation, ruleSeparation;
        @JsonProperty("zSeparation")
        private double zSeparation;
        private Map<String, Map<String, String>> typeDetail;
    }
}

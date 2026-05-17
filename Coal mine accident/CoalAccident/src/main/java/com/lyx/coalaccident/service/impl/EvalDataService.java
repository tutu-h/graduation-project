package com.lyx.coalaccident.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lyx.coalaccident.entity.EvaluationTest;
import com.lyx.coalaccident.entity.EvaluationTrain;
import com.lyx.coalaccident.mapper.EvaluationTestMapper;
import com.lyx.coalaccident.mapper.EvaluationTrainMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Service
public class EvalDataService {

    @Autowired private EvaluationTrainMapper trainMapper;
    @Autowired private EvaluationTestMapper testMapper;

    public void clearTrain() { trainMapper.delete(new QueryWrapper<>()); }
    public void clearTest() { testMapper.delete(new QueryWrapper<>()); }
    public void clearAll() { clearTrain(); clearTest(); }

    public List<EvaluationTrain> getAllTrain() {
        return trainMapper.selectList(new QueryWrapper<EvaluationTrain>().orderByAsc("id"));
    }
    public List<EvaluationTest> getAllTest() {
        return testMapper.selectList(new QueryWrapper<EvaluationTest>().orderByAsc("id"));
    }

    public long countTrain() { return trainMapper.selectCount(null); }
    public long countTest() { return testMapper.selectCount(null); }
    public long countTestAnomaly() {
        return testMapper.selectCount(new QueryWrapper<EvaluationTest>().eq("is_anomaly", 1));
    }
    public long countTestNormal() {
        return testMapper.selectCount(new QueryWrapper<EvaluationTest>().eq("is_anomaly", 0));
    }

    /**
     * 导入训练CSV（无标签，正常数据）
     */
    public int importTrainCsv(InputStream in, Long coalMineId) {
        List<String[]> rows = parseCsv(in);
        int count = 0;
        for (String[] f : rows) {
            EvaluationTrain d = new EvaluationTrain();
            d.setCoalMineId(coalMineId);
            fillFields(d, f);
            trainMapper.insert(d);
            count++;
        }
        log.info("训练数据导入: {}条", count);
        return count;
    }

    /**
     * 导入测试CSV（带标签 is_anomaly, anomaly_type）
     */
    public int importTestCsv(InputStream in, Long coalMineId) {
        List<String[]> rows = parseCsv(in);
        int count = 0;
        for (String[] f : rows) {
            EvaluationTest d = new EvaluationTest();
            d.setCoalMineId(coalMineId);
            fillFields(d, f);

            // 从最后一列读取标签
            String label = f.length > 9 ? f[9].trim().toLowerCase() : "";
            if (label.contains("normal") || label.isEmpty()) {
                d.setIsAnomaly(0); d.setAnomalyType("正常");
            } else if (label.contains("buildup") || label.contains("peak")) {
                d.setIsAnomaly(1);
                if (label.contains("gas")) d.setAnomalyType("瓦斯突出");
                else if (label.contains("fire")) d.setAnomalyType("火灾风险");
                else if (label.contains("vent")) d.setAnomalyType("通风故障");
                else d.setAnomalyType("异常");
            } else if (label.contains("drift")) {
                d.setIsAnomaly(1); d.setAnomalyType("多维漂移");
            } else if (label.contains("recovery")) {
                double gas = parseDbl(f, 1);
                d.setIsAnomaly(gas >= 1.0 ? 1 : 0);
                d.setAnomalyType(gas >= 1.0 ? "瓦斯突出" : "正常");
            }
            d.setDescription("CSV导入: " + label);
            testMapper.insert(d);
            count++;
        }
        log.info("测试数据导入: {}条", count);
        return count;
    }

    private List<String[]> parseCsv(InputStream in) {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            r.readLine(); // skip header
            String line;
            while ((line = r.readLine()) != null) {
                String[] f = line.split(",", -1);
                if (f.length >= 9) rows.add(f);
            }
        } catch (IOException e) { log.error("CSV读取失败", e); }
        return rows;
    }

    private void fillFields(Object obj, String[] f) {
        double gas = parseDbl(f, 1), co = parseDbl(f, 2), o2 = parseDbl(f, 3);
        double temp = parseDbl(f, 4), hum = parseDbl(f, 5), press = parseDbl(f, 6);
        double vent = parseDbl(f, 7), wind = parseDbl(f, 8);

        if (obj instanceof EvaluationTrain d) {
            d.setGasConcentration(gas); d.setCoConcentration(co);
            d.setOxygenConcentration(o2); d.setTemperature(temp);
            d.setHumidity(hum); d.setPressure(press / 10000.0);
            d.setVentilationRate(vent); d.setWindSpeed(wind);
            d.setCo2Concentration(0.04); d.setH2sConcentration(0.5);
            d.setWindPressure(100.0); d.setFanStatus(1);
            d.setSmokeConcentration(0.5); d.setRoofDisplacement(5.0);
            d.setAnchorStress(12.0); d.setMicroseismicCount(1);
            d.setWaterInflow(5.0); d.setWaterLevel(2.0);
            d.setShearerCurrent(55.0); d.setShearerTemperature(35.0);
            d.setConveyorStatus(0); d.setWinchSpeed(3.0);
            d.setVoltage(400.0); d.setElectricCurrent(55.0);
            d.setDustConcentration(30.0);
        } else if (obj instanceof EvaluationTest d) {
            d.setGasConcentration(gas); d.setCoConcentration(co);
            d.setOxygenConcentration(o2); d.setTemperature(temp);
            d.setHumidity(hum); d.setPressure(press / 10000.0);
            d.setVentilationRate(vent); d.setWindSpeed(wind);
            d.setCo2Concentration(0.04); d.setH2sConcentration(0.5);
            d.setWindPressure(100.0); d.setFanStatus(1);
            d.setSmokeConcentration(0.5); d.setRoofDisplacement(5.0);
            d.setAnchorStress(12.0); d.setMicroseismicCount(1);
            d.setWaterInflow(5.0); d.setWaterLevel(2.0);
            d.setShearerCurrent(55.0); d.setShearerTemperature(35.0);
            d.setConveyorStatus(0); d.setWinchSpeed(3.0);
            d.setVoltage(400.0); d.setElectricCurrent(55.0);
            d.setDustConcentration(30.0);
        }
    }

    private double parseDbl(String[] f, int i) {
        if (i >= f.length) return 0;
        try { return Double.parseDouble(f[i].trim()); }
        catch (NumberFormatException e) { return 0; }
    }
}

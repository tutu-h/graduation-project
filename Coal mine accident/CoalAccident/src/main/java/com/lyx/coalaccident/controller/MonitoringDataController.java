package com.lyx.coalaccident.controller;

import com.lyx.coalaccident.algorithm.IsolationForestAnomalyDetector;
import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.dto.MonitoringDataDTO;
import com.lyx.coalaccident.entity.MonitoringData;
import com.lyx.coalaccident.service.MonitoringDataService;
// import com.lyx.coalaccident.service.impl.CsvDataImportService; // 已删除，用 EvalDataService 替代
import com.lyx.coalaccident.websocket.MonitoringDataSimulator;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/monitoring-data")
public class MonitoringDataController {

    @Autowired
    private MonitoringDataService monitoringDataService;

    // @Autowired
    // private CsvDataImportService csvDataImportService; // 已删除

    @Autowired
    private IsolationForestAnomalyDetector anomalyDetector;

    /**
     * 获取所有监测数据
     */
    @GetMapping
    public Result getAllMonitoringData() {
        List<MonitoringData> list = monitoringDataService.getAll();
        return Result.success(list);
    }

    /**
     * 根据ID获取监测数据
     */
    @GetMapping("/{id}")
    public Result getMonitoringDataById(@PathVariable Long id) {
        MonitoringData data = monitoringDataService.getById(id);
        if (data == null) {
            return Result.error("监测数据不存在");
        }
        return Result.success(data);
    }

    /**
     * 根据煤矿ID分页查询监测数据
     */
    @GetMapping("/coal-mine/{coalMineId}")
    public Result getByCoalMineId(
            @PathVariable Long coalMineId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<MonitoringData> page = monitoringDataService.getByCoalMineId(coalMineId, pageNum, pageSize);
        return Result.success(page);
    }

    /**
     * 获取煤矿最新N条监测数据
     */
    @GetMapping("/recent/{coalMineId}")
    public Result getRecentData(
            @PathVariable Long coalMineId,
            @RequestParam(defaultValue = "10") int limit) {
        List<MonitoringData> list = monitoringDataService.getRecentByCoalMineId(coalMineId, limit);
        return Result.success(list);
    }

    /**
     * 根据时间范围查询监测数据
     */
    @GetMapping("/time-range/{coalMineId}")
    public Result getByTimeRange(
            @PathVariable Long coalMineId,
            @RequestParam String startTime,
            @RequestParam String endTime) {
        List<MonitoringData> list = monitoringDataService.getByTimeRange(coalMineId, startTime, endTime);
        return Result.success(list);
    }

    /**
     * 查询预警数据（橙色和红色预警）
     * 返回所有已持久化的橙色和红色预警记录
     */
    @GetMapping("/warnings")
    public Result getWarningData(
            @RequestParam(required = false) Long coalMineId,
            @RequestParam(required = false) Integer warningLevel,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        // 调用Service层获取预警数据
        List<MonitoringData> list = monitoringDataService.getWarningData(coalMineId, warningLevel);
        // 简单的分页处理
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, list.size());
        List<MonitoringData> pageData = start < list.size() ? list.subList(start, end) : List.of();
        return Result.success(pageData);
    }

    /**
     * 创建监测数据
     */
    @PostMapping
    public Result createMonitoringData(@Valid @RequestBody MonitoringDataDTO dto) {
        MonitoringData data = convertDtoToEntity(dto);
        MonitoringData created = monitoringDataService.create(data);
        return Result.success(created);
    }

    /**
     * 更新监测数据
     */
    @PutMapping("/{id}")
    public Result updateMonitoringData(@PathVariable Long id, @Valid @RequestBody MonitoringDataDTO dto) {
        MonitoringData data = convertDtoToEntity(dto);
        data.setId(id);
        monitoringDataService.update(data);
        return Result.success("更新成功");
    }

    /**
     * 删除监测数据
     */
    @DeleteMapping("/{id}")
    public Result deleteMonitoringData(@PathVariable Long id) {
        try {
            monitoringDataService.delete(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }

    /**
     * 导入CSV监测数据到 monitoring_data 表
     * 支持 10 列简化格式：
     * timestamp, gas_concentration, co_concentration, oxygen_concentration,
     * temperature, humidity, pressure, ventilation_rate, wind_speed, event_label
     */
    @PostMapping("/import-csv")
    public Result importCsvData(@RequestParam("file") MultipartFile file,
                                @RequestParam("coalMineId") Long coalMineId) {
        if (file.isEmpty()) {
            return Result.error("请选择CSV文件");
        }
        if (coalMineId == null) {
            return Result.error("请选择目标煤矿");
        }

        try {
            List<String[]> rows = parseCsv(file);
            if (rows.isEmpty()) {
                return Result.error("CSV中没有可导入的数据");
            }

            int successCount = 0;
            int failedCount = 0;
            LocalDateTime baseTime = LocalDateTime.now().minusMinutes(rows.size());

            for (int i = 0; i < rows.size(); i++) {
                String[] row = rows.get(i);
                try {
                    MonitoringData data = buildMonitoringData(row, coalMineId, baseTime.plusMinutes(i));
                    monitoringDataService.create(data);
                    successCount++;
                } catch (Exception e) {
                    failedCount++;
                }
            }

            return Result.success(Map.of(
                    "successCount", successCount,
                    "failedCount", failedCount
            ));
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 从数据库已导入的数据训练孤立森林模型
     */
    @PostMapping("/train-model")
    public Result trainModel() {
        try {
            // 从数据库加载监测数据用于训练
            List<MonitoringData> allData = monitoringDataService.getAll();
            if (allData.isEmpty()) {
                return Result.error("数据库中没有监测数据，请先导入数据");
            }

            // 转换为算法需要的格式并添加到训练样本
            for (MonitoringData data : allData) {
                anomalyDetector.addTrainingSample(data);
            }

            // 训练模型
            boolean success = anomalyDetector.trainModel();
            if (success) {
                return Result.success("模型训练成功！样本数: "
                        + anomalyDetector.getTrainingSampleCount());
            } else {
                return Result.error("模型训练失败，请检查样本数量是否充足");
            }
        } catch (Exception e) {
            return Result.error("训练失败: " + e.getMessage());
        }
    }

    /**
     * 获取模型状态
     */
    @GetMapping("/model-status")
    public Result getModelStatus() {
        return Result.success(java.util.Map.of(
            "trained", anomalyDetector.isModelTrained(),
            "sampleCount", anomalyDetector.getTrainingSampleCount(),
            "databaseMode", MonitoringDataSimulator.isUseDatabaseMode()
        ));
    }

    /**
     * 切换数据源模式
     * @param dbMode true=数据库模式(使用导入的真实数据), false=随机模拟模式
     */
    @PostMapping("/toggle-mode")
    public Result toggleDataMode(@RequestParam(defaultValue = "true") boolean dbMode) {
        MonitoringDataSimulator.setUseDatabaseMode(dbMode);
        return Result.success("已切换为: " + (dbMode ? "数据库模式" : "随机模拟模式"));
    }

    /**
     * DTO转换为实体
     */
    private MonitoringData convertDtoToEntity(MonitoringDataDTO dto) {
        MonitoringData data = new MonitoringData();
        data.setMonitoringDate(dto.getMonitoringDate());

        // 气体监测
        data.setGasConcentration(dto.getGasConcentration());
        data.setCoConcentration(dto.getCoConcentration());
        data.setOxygenConcentration(dto.getOxygenConcentration());
        data.setCo2Concentration(dto.getCo2Concentration());
        data.setH2sConcentration(dto.getH2sConcentration());

        // 环境监测
        data.setTemperature(dto.getTemperature());
        data.setHumidity(dto.getHumidity());
        data.setPressure(dto.getPressure());

        // 通风监测
        data.setVentilationRate(dto.getVentilationRate());
        data.setWindSpeed(dto.getWindSpeed());
        data.setWindPressure(dto.getWindPressure());
        data.setFanStatus(dto.getFanStatus());

        // 火灾监测
        data.setSmokeConcentration(dto.getSmokeConcentration());

        // 顶板与冲击地压监测
        data.setRoofDisplacement(dto.getRoofDisplacement());
        data.setAnchorStress(dto.getAnchorStress());
        data.setMicroseismicCount(dto.getMicroseismicCount());

        // 水害监测
        data.setWaterInflow(dto.getWaterInflow());
        data.setWaterLevel(dto.getWaterLevel());

        // 设备安全监测
        data.setShearerCurrent(dto.getShearerCurrent());
        data.setShearerTemperature(dto.getShearerTemperature());
        data.setConveyorStatus(dto.getConveyorStatus());
        data.setWinchSpeed(dto.getWinchSpeed());
        data.setVoltage(dto.getVoltage());
        data.setElectricCurrent(dto.getElectricCurrent());

        // 其他
        data.setDustConcentration(dto.getDustConcentration());
        data.setIsNormal(dto.getIsNormal() != null && dto.getIsNormal() ? 1 : 0);
        data.setNotes(dto.getNotes());
        data.setCoalMineId(dto.getCoalMineId());

        return data;
    }

    private List<String[]> parseCsv(MultipartFile file) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line = reader.readLine(); // skip header
            if (line == null) {
                return rows;
            }

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] fields = line.split(",", -1);
                if (fields.length >= 9) {
                    rows.add(fields);
                }
            }
        }
        return rows;
    }

    private MonitoringData buildMonitoringData(String[] f, Long coalMineId, LocalDateTime monitoringTime) {
        MonitoringData data = new MonitoringData();
        data.setCoalMineId(coalMineId);
        data.setMonitoringDate(monitoringTime);

        data.setGasConcentration(parseDouble(f, 1));
        data.setCoConcentration(parseDouble(f, 2));
        data.setOxygenConcentration(parseDouble(f, 3));
        data.setTemperature(parseDouble(f, 4));
        data.setHumidity(parseDouble(f, 5));
        data.setPressure(parseDouble(f, 6) / 10000.0);
        data.setVentilationRate(parseDouble(f, 7));
        data.setWindSpeed(parseDouble(f, 8));

        // 简化数据集中没有的字段用安全默认值补齐
        data.setCo2Concentration(0.04);
        data.setH2sConcentration(0.5);
        data.setWindPressure(100.0);
        data.setFanStatus(1);
        data.setSmokeConcentration(0.5);
        data.setRoofDisplacement(5.0);
        data.setAnchorStress(12.0);
        data.setMicroseismicCount(1);
        data.setWaterInflow(5.0);
        data.setWaterLevel(2.0);
        data.setShearerCurrent(55.0);
        data.setShearerTemperature(35.0);
        data.setConveyorStatus(0);
        data.setWinchSpeed(3.0);
        data.setVoltage(400.0);
        data.setElectricCurrent(55.0);
        data.setDustConcentration(30.0);

        String label = f.length > 9 ? f[9].trim().toLowerCase() : "";
        boolean normal = label.isEmpty() || label.contains("normal");
        data.setIsNormal(normal ? 1 : 0);
        data.setNotes(label.isEmpty() ? "CSV导入" : "CSV导入: " + label);

        return data;
    }

    private double parseDouble(String[] f, int index) {
        if (index >= f.length) {
            return 0.0;
        }
        try {
            return Double.parseDouble(f[index].trim());
        } catch (Exception e) {
            return 0.0;
        }
    }
}

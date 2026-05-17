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

import java.io.IOException;
import java.util.List;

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

    // ===== CSV导入已移至 EvaluationDataController =====
    // /**
    //  * 导入CSV监测数据
    //  */
    // @PostMapping("/import-csv")
    // public Result importCsvData(...)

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
}
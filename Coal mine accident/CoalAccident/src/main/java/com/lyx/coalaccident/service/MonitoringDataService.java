package com.lyx.coalaccident.service;

import com.lyx.coalaccident.entity.MonitoringData;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

public interface MonitoringDataService {
    List<MonitoringData> getAll();
    MonitoringData getById(Long id);
    MonitoringData create(MonitoringData monitoringData);
    void update(MonitoringData monitoringData);
    void delete(Long id);
    
    // 额外方法
    Page<MonitoringData> getByCoalMineId(Long coalMineId, int pageNum, int pageSize);
    List<MonitoringData> getRecentByCoalMineId(Long coalMineId, int limit);
    List<MonitoringData> getByTimeRange(Long coalMineId, String startTime, String endTime);
    
    // 预警相关方法
    /**
     * 查询预警数据（橙色和红色预警）
     * @param coalMineId 煤矿ID（可选）
     * @param warningLevel 预警等级（可选，4=橙色，5=红色）
     * @return 预警数据列表
     */
    List<MonitoringData> getWarningData(Long coalMineId, Integer warningLevel);
}
package com.lyx.coalaccident.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lyx.coalaccident.entity.MonitoringData;
import com.lyx.coalaccident.mapper.MonitoringDataMapper;
import com.lyx.coalaccident.service.MonitoringDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MonitoringDataServiceImpl implements MonitoringDataService {

    @Autowired
    private MonitoringDataMapper monitoringDataMapper;

    @Override
    public List<MonitoringData> getAll() {
        QueryWrapper<MonitoringData> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("monitoring_date");
        return monitoringDataMapper.selectList(wrapper);
    }

    @Override
    public MonitoringData getById(Long id) {
        return monitoringDataMapper.selectById(id);
    }

    @Override
    public MonitoringData create(MonitoringData monitoringData) {
        monitoringDataMapper.insert(monitoringData);
        return monitoringData;
    }

    @Override
    public void update(MonitoringData monitoringData) {
        monitoringDataMapper.updateById(monitoringData);
    }

    @Override
    public void delete(Long id) {
        monitoringDataMapper.deleteById(id);
    }

    @Override
    public Page<MonitoringData> getByCoalMineId(Long coalMineId, int pageNum, int pageSize) {
        Page<MonitoringData> page = new Page<>(pageNum, pageSize);
        QueryWrapper<MonitoringData> wrapper = new QueryWrapper<>();
        wrapper.eq("coal_mine_id", coalMineId);
        wrapper.orderByDesc("monitoring_date");
        return monitoringDataMapper.selectPage(page, wrapper);
    }

    @Override
    public List<MonitoringData> getRecentByCoalMineId(Long coalMineId, int limit) {
        QueryWrapper<MonitoringData> wrapper = new QueryWrapper<>();
        wrapper.eq("coal_mine_id", coalMineId);
        wrapper.orderByDesc("monitoring_date");
        wrapper.last("LIMIT " + limit);
        return monitoringDataMapper.selectList(wrapper);
    }

    @Override
    public List<MonitoringData> getByTimeRange(Long coalMineId, String startTime, String endTime) {
        QueryWrapper<MonitoringData> wrapper = new QueryWrapper<>();
        wrapper.eq("coal_mine_id", coalMineId);
        wrapper.between("monitoring_date", startTime, endTime);
        wrapper.orderByDesc("monitoring_date");
        return monitoringDataMapper.selectList(wrapper);
    }

    @Override
    public List<MonitoringData> getWarningData(Long coalMineId, Integer warningLevel) {
        QueryWrapper<MonitoringData> wrapper = new QueryWrapper<>();
        
        // 只查询有预警等级的数据（橙色4和红色5）
        wrapper.isNotNull("warning_level");
        wrapper.in("warning_level", 4, 5);
        
        // 如果指定了煤矿ID
        if (coalMineId != null) {
            wrapper.eq("coal_mine_id", coalMineId);
        }
        
        // 如果指定了预警等级
        if (warningLevel != null) {
            wrapper.eq("warning_level", warningLevel);
        }
        
        // 按时间倒序
        wrapper.orderByDesc("monitoring_date");
        
        return monitoringDataMapper.selectList(wrapper);
    }
}
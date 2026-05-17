package com.lyx.coalaccident.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.mapper.AccidentMapper;
import com.lyx.coalaccident.mapper.CoalMineMapper;
import com.lyx.coalaccident.mapper.PersonnelMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final AccidentMapper accidentMapper;
    private final CoalMineMapper coalMineMapper;
    private final PersonnelMapper personnelMapper;

    public StatisticsController(AccidentMapper accidentMapper, CoalMineMapper coalMineMapper, PersonnelMapper personnelMapper) {
        this.accidentMapper = accidentMapper;
        this.coalMineMapper = coalMineMapper;
        this.personnelMapper = personnelMapper;
    }

    @GetMapping("/dashboard")
    public Result<?> dashboard() {
        long totalAccidents = accidentMapper.selectCount(null);
        long unhandledAccidents = accidentMapper.selectCount(new QueryWrapper<com.lyx.coalaccident.entity.Accident>()
                .eq("status", "未处理"));
        long processingAccidents = accidentMapper.selectCount(new QueryWrapper<com.lyx.coalaccident.entity.Accident>()
                .eq("status", "处理中"));
        long mines = coalMineMapper.selectCount(null);
        long personnel = personnelMapper.selectCount(null);

        Map<String, Object> data = new HashMap<>();
        data.put("totalAccidents", totalAccidents);
        data.put("unhandledAccidents", unhandledAccidents);
        data.put("processingAccidents", processingAccidents);
        data.put("totalMines", mines);
        data.put("totalPersonnel", personnel);
        return Result.success(data);
    }

    @GetMapping("/accident-type")
    public Result<?> accidentType() {
        List<Map<String, Object>> list = accidentMapper.countByType();
        return Result.success(list);
    }

    @GetMapping("/accident-severity")
    public Result<?> accidentSeverity() {
        List<Map<String, Object>> list = accidentMapper.countBySeverity();
        return Result.success(list);
    }

    @GetMapping("/monthly-accidents")
    public Result<?> monthlyAccidents() {
        List<Map<String, Object>> list = accidentMapper.countMonthly();
        return Result.success(list);
    }
}


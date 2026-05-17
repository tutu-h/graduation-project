package com.lyx.coalaccident.controller;

import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.dto.SafetyInspectionDTO;
import com.lyx.coalaccident.entity.SafetyInspection;
import com.lyx.coalaccident.service.SafetyInspectionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/safety-inspections")
public class SafetyInspectionController {

    @Autowired
    private SafetyInspectionService safetyInspectionService;

    @GetMapping
    public Result getAllSafetyInspections() {
        List<SafetyInspection> list = safetyInspectionService.getAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getSafetyInspectionById(@PathVariable Long id) {
        SafetyInspection inspection = safetyInspectionService.getById(id);
        if (inspection == null) {
            return Result.error("安全检查记录不存在");
        }
        return Result.success(inspection);
    }

    @PostMapping
    public Result createSafetyInspection(@Valid @RequestBody SafetyInspectionDTO dto) {
        SafetyInspection inspection = new SafetyInspection();
        inspection.setInspectionDate(dto.getInspectionDate());
        inspection.setInspector(dto.getInspector());
        inspection.setInspectionType(dto.getInspectionType());
        inspection.setInspectionContent(dto.getInspectionContent());
        inspection.setResult(dto.getResult());
        inspection.setHazardCount(dto.getHazardCount());
        inspection.setCoalMineId(dto.getCoalMineId());
        inspection.setStatus(dto.getStatus());
        SafetyInspection created = safetyInspectionService.create(inspection);
        return Result.success(created);
    }

    @PutMapping("/{id}")
    public Result updateSafetyInspection(@PathVariable Long id, @Valid @RequestBody SafetyInspectionDTO dto) {
        SafetyInspection inspection = new SafetyInspection();
        inspection.setId(id);
        inspection.setInspectionDate(dto.getInspectionDate());
        inspection.setInspector(dto.getInspector());
        inspection.setInspectionType(dto.getInspectionType());
        inspection.setInspectionContent(dto.getInspectionContent());
        inspection.setResult(dto.getResult());
        inspection.setHazardCount(dto.getHazardCount());
        inspection.setCoalMineId(dto.getCoalMineId());
        inspection.setStatus(dto.getStatus());
        safetyInspectionService.update(inspection);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result deleteSafetyInspection(@PathVariable Long id) {
        try {
            safetyInspectionService.delete(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}

package com.lyx.coalaccident.controller;

import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.dto.AccidentDTO;
import com.lyx.coalaccident.entity.Accident;
import com.lyx.coalaccident.service.AccidentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accidents")
public class AccidentController {

    @Autowired
    private AccidentService accidentService;

    @GetMapping
    public Result getAllAccidents() {
        List<Accident> list = accidentService.getAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getAccidentById(@PathVariable Long id) {
        Accident accident = accidentService.getById(id);
        if (accident == null) {
            return Result.error("事故记录不存在");
        }
        return Result.success(accident);
    }

    @PostMapping
    public Result createAccident(@Valid @RequestBody AccidentDTO dto) {
        Accident accident = new Accident();
        accident.setAccidentDate(dto.getAccidentDate());
        accident.setAccidentType(dto.getAccidentType());
        accident.setSeverity(dto.getSeverity());
        accident.setDescription(dto.getDescription());
        accident.setCasualties(dto.getCasualties());
        accident.setInjuries(dto.getInjuries());
        accident.setEconomicLoss(dto.getEconomicLoss());
        accident.setStatus(dto.getStatus());
        accident.setCoalMineId(dto.getCoalMineId());
        accident.setHandler(dto.getHandler());
        accident.setHandleDate(dto.getHandleDate());
        accident.setHandleResult(dto.getHandleResult());
        Accident created = accidentService.create(accident);
        return Result.success(created);
    }

    @PutMapping("/{id}")
    public Result updateAccident(@PathVariable Long id, @Valid @RequestBody AccidentDTO dto) {
        Accident accident = new Accident();
        accident.setId(id);
        accident.setAccidentDate(dto.getAccidentDate());
        accident.setAccidentType(dto.getAccidentType());
        accident.setSeverity(dto.getSeverity());
        accident.setDescription(dto.getDescription());
        accident.setCasualties(dto.getCasualties());
        accident.setInjuries(dto.getInjuries());
        accident.setEconomicLoss(dto.getEconomicLoss());
        accident.setStatus(dto.getStatus());
        accident.setCoalMineId(dto.getCoalMineId());
        accident.setHandler(dto.getHandler());
        accident.setHandleDate(dto.getHandleDate());
        accident.setHandleResult(dto.getHandleResult());
        accidentService.update(accident);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result deleteAccident(@PathVariable Long id) {
        try {
            accidentService.delete(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}

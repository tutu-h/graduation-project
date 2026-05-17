package com.lyx.coalaccident.controller;

import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.dto.CoalMineDTO;
import com.lyx.coalaccident.entity.CoalMine;
import com.lyx.coalaccident.service.CoalMineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/coal-mines")
public class CoalMineController {

    @Autowired
    private CoalMineService coalMineService;

    @GetMapping
    public Result getAllCoalMines() {
        List<CoalMine> list = coalMineService.getAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getCoalMineById(@PathVariable Long id) {
        CoalMine coalMine = coalMineService.getById(id);
        if (coalMine == null) {
            return Result.error("煤矿不存在");
        }
        return Result.success(coalMine);
    }

    @PostMapping
    public Result createCoalMine(@Valid @RequestBody CoalMineDTO dto) {
        CoalMine coalMine = new CoalMine();
        coalMine.setName(dto.getName());
        coalMine.setLocation(dto.getLocation());
        coalMine.setCapacity(dto.getCapacity() != null ? dto.getCapacity().toString() : null);
        coalMine.setEstablishedDate(dto.getEstablishedDate());
        coalMine.setContactPerson(dto.getContactPerson());
        coalMine.setContactPhone(dto.getContactPhone());
        coalMine.setStatus(dto.getStatus());
        coalMine.setDescription(dto.getDescription());
        CoalMine created = coalMineService.create(coalMine);
        return Result.success(created);
    }

    @PutMapping("/{id}")
    public Result updateCoalMine(@PathVariable Long id, @Valid @RequestBody CoalMineDTO dto) {
        CoalMine coalMine = new CoalMine();
        coalMine.setId(id);
        coalMine.setName(dto.getName());
        coalMine.setLocation(dto.getLocation());
        coalMine.setCapacity(dto.getCapacity() != null ? dto.getCapacity().toString() : null);
        coalMine.setEstablishedDate(dto.getEstablishedDate());
        coalMine.setContactPerson(dto.getContactPerson());
        coalMine.setContactPhone(dto.getContactPhone());
        coalMine.setStatus(dto.getStatus());
        coalMine.setDescription(dto.getDescription());
        coalMineService.update(coalMine);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result deleteCoalMine(@PathVariable Long id) {
        try {
            coalMineService.delete(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}

package com.lyx.coalaccident.controller;

import com.lyx.coalaccident.common.Result;
import com.lyx.coalaccident.dto.PersonnelDTO;
import com.lyx.coalaccident.entity.Personnel;
import com.lyx.coalaccident.service.PersonnelService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personnel")
public class PersonnelController {

    @Autowired
    private PersonnelService personnelService;

    @GetMapping
    public Result getAllPersonnel() {
        List<Personnel> list = personnelService.getAll();
        return Result.success(list);
    }

    @GetMapping("/{id}")
    public Result getPersonnelById(@PathVariable Long id) {
        Personnel personnel = personnelService.getById(id);
        if (personnel == null) {
            return Result.error("人员信息不存在");
        }
        return Result.success(personnel);
    }

    @PostMapping
    public Result createPersonnel(@Valid @RequestBody PersonnelDTO dto) {
        Personnel personnel = new Personnel();
        personnel.setName(dto.getName());
        personnel.setIdCard(dto.getIdCard());
        personnel.setGender(dto.getGender());
        personnel.setAge(dto.getAge());
        personnel.setPosition(dto.getPosition());
        personnel.setDepartment(dto.getDepartment());
        personnel.setPhone(dto.getPhone());
        personnel.setHireDate(dto.getHireDate());
        personnel.setStatus(dto.getStatus());
        personnel.setCoalMineId(dto.getCoalMineId());
        Personnel created = personnelService.create(personnel);
        return Result.success(created);
    }

    @PutMapping("/{id}")
    public Result updatePersonnel(@PathVariable Long id, @Valid @RequestBody PersonnelDTO dto) {
        Personnel personnel = new Personnel();
        personnel.setId(id);
        personnel.setName(dto.getName());
        personnel.setIdCard(dto.getIdCard());
        personnel.setGender(dto.getGender());
        personnel.setAge(dto.getAge());
        personnel.setPosition(dto.getPosition());
        personnel.setDepartment(dto.getDepartment());
        personnel.setPhone(dto.getPhone());
        personnel.setHireDate(dto.getHireDate());
        personnel.setStatus(dto.getStatus());
        personnel.setCoalMineId(dto.getCoalMineId());
        personnelService.update(personnel);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result deletePersonnel(@PathVariable Long id) {
        try {
            personnelService.delete(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}

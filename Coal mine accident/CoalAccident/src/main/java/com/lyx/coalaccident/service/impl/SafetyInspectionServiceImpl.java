package com.lyx.coalaccident.service.impl;

import com.lyx.coalaccident.entity.SafetyInspection;
import com.lyx.coalaccident.mapper.SafetyInspectionMapper;
import com.lyx.coalaccident.service.SafetyInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SafetyInspectionServiceImpl implements SafetyInspectionService {

    @Autowired
    private SafetyInspectionMapper safetyInspectionMapper;

    @Override
    public List<SafetyInspection> getAll() {
        return safetyInspectionMapper.selectList(null);
    }

    @Override
    public SafetyInspection getById(Long id) {
        return safetyInspectionMapper.selectById(id);
    }

    @Override
    public SafetyInspection create(SafetyInspection safetyInspection) {
        safetyInspectionMapper.insert(safetyInspection);
        return safetyInspection;
    }

    @Override
    public void update(SafetyInspection safetyInspection) {
        safetyInspectionMapper.updateById(safetyInspection);
    }

    @Override
    public void delete(Long id) {
        safetyInspectionMapper.deleteById(id);
    }
}

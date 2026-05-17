package com.lyx.coalaccident.service;

import com.lyx.coalaccident.entity.SafetyInspection;

import java.util.List;

public interface SafetyInspectionService {
    List<SafetyInspection> getAll();
    SafetyInspection getById(Long id);
    SafetyInspection create(SafetyInspection safetyInspection);
    void update(SafetyInspection safetyInspection);
    void delete(Long id);
}

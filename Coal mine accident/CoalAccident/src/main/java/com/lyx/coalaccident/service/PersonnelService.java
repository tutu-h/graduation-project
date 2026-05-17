package com.lyx.coalaccident.service;

import com.lyx.coalaccident.entity.Personnel;

import java.util.List;

public interface PersonnelService {
    List<Personnel> getAll();
    Personnel getById(Long id);
    Personnel create(Personnel personnel);
    void update(Personnel personnel);
    void delete(Long id);
}

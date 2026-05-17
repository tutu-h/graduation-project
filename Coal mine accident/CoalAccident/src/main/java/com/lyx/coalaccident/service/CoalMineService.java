package com.lyx.coalaccident.service;

import com.lyx.coalaccident.entity.CoalMine;

import java.util.List;

public interface CoalMineService {
    List<CoalMine> getAll();
    CoalMine getById(Long id);
    CoalMine create(CoalMine coalMine);
    void update(CoalMine coalMine);
    void delete(Long id);
}

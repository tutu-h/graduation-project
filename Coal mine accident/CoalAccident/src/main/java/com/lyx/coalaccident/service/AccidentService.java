package com.lyx.coalaccident.service;

import com.lyx.coalaccident.entity.Accident;

import java.util.List;

public interface AccidentService {
    List<Accident> getAll();
    Accident getById(Long id);
    Accident create(Accident accident);
    void update(Accident accident);
    void delete(Long id);
}

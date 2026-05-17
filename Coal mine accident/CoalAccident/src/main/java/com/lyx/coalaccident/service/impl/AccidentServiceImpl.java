package com.lyx.coalaccident.service.impl;

import com.lyx.coalaccident.entity.Accident;
import com.lyx.coalaccident.mapper.AccidentMapper;
import com.lyx.coalaccident.service.AccidentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccidentServiceImpl implements AccidentService {

    @Autowired
    private AccidentMapper accidentMapper;

    @Override
    public List<Accident> getAll() {
        return accidentMapper.selectList(null);
    }

    @Override
    public Accident getById(Long id) {
        return accidentMapper.selectById(id);
    }

    @Override
    public Accident create(Accident accident) {
        accidentMapper.insert(accident);
        return accident;
    }

    @Override
    public void update(Accident accident) {
        accidentMapper.updateById(accident);
    }

    @Override
    public void delete(Long id) {
        accidentMapper.deleteById(id);
    }
}

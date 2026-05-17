package com.lyx.coalaccident.service.impl;

import com.lyx.coalaccident.entity.CoalMine;
import com.lyx.coalaccident.mapper.CoalMineMapper;
import com.lyx.coalaccident.service.CoalMineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoalMineServiceImpl implements CoalMineService {

    @Autowired
    private CoalMineMapper coalMineMapper;

    @Override
    public List<CoalMine> getAll() {
        return coalMineMapper.selectList(null);
    }

    @Override
    public CoalMine getById(Long id) {
        return coalMineMapper.selectById(id);
    }

    @Override
    public CoalMine create(CoalMine coalMine) {
        coalMineMapper.insert(coalMine);
        return coalMine;
    }

    @Override
    public void update(CoalMine coalMine) {
        coalMineMapper.updateById(coalMine);
    }

    @Override
    public void delete(Long id) {
        coalMineMapper.deleteById(id);
    }
}

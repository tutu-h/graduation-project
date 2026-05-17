package com.lyx.coalaccident.service.impl;

import com.lyx.coalaccident.entity.CoalMine;
import com.lyx.coalaccident.entity.Personnel;
import com.lyx.coalaccident.mapper.CoalMineMapper;
import com.lyx.coalaccident.mapper.PersonnelMapper;
import com.lyx.coalaccident.service.PersonnelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonnelServiceImpl implements PersonnelService {

    @Autowired
    private PersonnelMapper personnelMapper;

    @Autowired
    private CoalMineMapper coalMineMapper;

    @Override
    public List<Personnel> getAll() {
        List<Personnel> list = personnelMapper.selectList(null);
        // 关联煤矿名称
        for (Personnel p : list) {
            if (p.getCoalMineId() != null) {
                CoalMine mine = coalMineMapper.selectById(p.getCoalMineId());
                if (mine != null) {
                    p.setCoalMineName(mine.getName());
                }
            }
        }
        return list;
    }

    @Override
    public Personnel getById(Long id) {
        Personnel personnel = personnelMapper.selectById(id);
        if (personnel != null && personnel.getCoalMineId() != null) {
            CoalMine mine = coalMineMapper.selectById(personnel.getCoalMineId());
            if (mine != null) {
                personnel.setCoalMineName(mine.getName());
            }
        }
        return personnel;
    }

    @Override
    public Personnel create(Personnel personnel) {
        personnelMapper.insert(personnel);
        return personnel;
    }

    @Override
    public void update(Personnel personnel) {
        personnelMapper.updateById(personnel);
    }

    @Override
    public void delete(Long id) {
        personnelMapper.deleteById(id);
    }
}

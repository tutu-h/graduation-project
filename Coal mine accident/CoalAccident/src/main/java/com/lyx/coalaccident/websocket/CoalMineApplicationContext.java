package com.lyx.coalaccident.websocket;

import com.lyx.coalaccident.mapper.CoalMineMapper;

/**
 * 用于在非Spring管理的上下文中获取Bean的工具类
 */
public class CoalMineApplicationContext {
    
    private static CoalMineMapper coalMineMapper;
    
    public static void setCoalMineMapper(CoalMineMapper mapper) {
        coalMineMapper = mapper;
    }
    
    public static CoalMineMapper getCoalMineMapper() {
        return coalMineMapper;
    }
}

package com.lyx.coalaccident.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lyx.coalaccident.entity.Accident;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface AccidentMapper extends BaseMapper<Accident> {

    @Select("""
            SELECT accident_type AS name, COUNT(*) AS value
            FROM accident
            GROUP BY accident_type
            ORDER BY value DESC
            """)
    List<Map<String, Object>> countByType();

    @Select("""
            SELECT severity AS name, COUNT(*) AS value
            FROM accident
            GROUP BY severity
            ORDER BY value DESC
            """)
    List<Map<String, Object>> countBySeverity();

    @Select("""
            SELECT DATE_FORMAT(STR_TO_DATE(accident_date, '%Y-%m-%d'), '%Y-%m') AS month,
                   COUNT(*) AS count
            FROM accident
            WHERE accident_date IS NOT NULL AND accident_date <> ''
            GROUP BY month
            ORDER BY month
            """)
    List<Map<String, Object>> countMonthly();
}

package com.lyx.coalaccident.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("safety_inspection")
public class SafetyInspection {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String inspectionDate;

    private String inspector;

    private String inspectionType;

    private String inspectionContent;

    private String result;

    private Integer hazardCount;

    private Long coalMineId;

    private String status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(exist = false)
    private String coalMineName;
}

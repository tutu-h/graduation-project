package com.lyx.coalaccident.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("accident")
public class Accident {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String accidentDate;

    private String accidentType;

    private String severity;

    private String description;

    private Integer casualties;

    private Integer injuries;

    private Double economicLoss;

    private String status;

    private Long coalMineId;

    private String handler;

    private String handleDate;

    private String handleResult;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableField(exist = false)
    private String coalMineName;
}

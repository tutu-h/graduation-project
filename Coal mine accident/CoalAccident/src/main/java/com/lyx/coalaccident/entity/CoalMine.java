package com.lyx.coalaccident.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("coal_mine")
public class CoalMine {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String location;

    private String capacity;

    private String establishedDate;

    private String contactPerson;

    private String contactPhone;

    private String status;

    private String description;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}

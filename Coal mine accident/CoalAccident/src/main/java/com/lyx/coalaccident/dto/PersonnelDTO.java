package com.lyx.coalaccident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PersonnelDTO {
    private Long id;
    @NotBlank(message = "姓名不能为空")
    private String name;
    private String idCard;
    private String gender;
    private Integer age;
    private String position;
    private String department;
    private String phone;
    private String hireDate;
    private String status;
    @NotNull(message = "煤矿ID不能为空")
    private Long coalMineId;
}

package com.lyx.coalaccident.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CoalMineDTO {
    private Long id;
    @NotBlank(message = "煤矿名称不能为空")
    private String name;
    private String location;
    private Integer capacity;
    private String establishedDate;
    private String contactPerson;
    private String contactPhone;
    private String status;
    private String description;
}

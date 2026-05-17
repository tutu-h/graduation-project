package com.lyx.coalaccident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AccidentDTO {
    private Long id;
    @NotBlank(message = "事故日期不能为空")
    private String accidentDate;
    @NotBlank(message = "事故类型不能为空")
    private String accidentType;
    private String severity;
    private String description;
    private Integer casualties;
    private Integer injuries;
    private Double economicLoss;
    private String status;
    @NotNull(message = "煤矿ID不能为空")
    private Long coalMineId;
    private String handler;
    private String handleDate;
    private String handleResult;
}

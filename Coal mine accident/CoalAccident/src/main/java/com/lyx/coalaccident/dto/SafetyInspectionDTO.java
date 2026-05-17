package com.lyx.coalaccident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SafetyInspectionDTO {
    private Long id;
    @NotBlank(message = "检查日期不能为空")
    private String inspectionDate;
    private String inspector;
    private String inspectionType;
    private String inspectionContent;
    private String result;
    private Integer hazardCount;
    @NotNull(message = "煤矿ID不能为空")
    private Long coalMineId;
    private String status;
}

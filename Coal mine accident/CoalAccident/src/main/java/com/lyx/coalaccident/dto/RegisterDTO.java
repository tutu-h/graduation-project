package com.lyx.coalaccident.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterDTO {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 64, message = "密码至少6位")
    @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).{6,}$",
            message = "密码必须包含数字和字母"
    )
    private String password;
    private String realName;
    @NotBlank(message = "联系电话不能为空")
    @Pattern(regexp = "^\\+86\\s*1[3-9]\\d{9}$", message = "联系电话必须为+86格式手机号，例如：+8613800138000")
    private String phone;
    private String email;
}

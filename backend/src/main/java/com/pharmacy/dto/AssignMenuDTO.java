package com.pharmacy.dto;

import lombok.Data;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 角色授权参数
 */
@Data
public class AssignMenuDTO {

    @NotNull(message = "角色不能为空")
    private Long roleId;

    private List<Long> menuIds;
}

package com.example.lotterysystem.service.dto;

import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import com.example.lotterysystem.service.enums.ActivityUserEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class ConvertToAimStatus {
    @NotNull(message = "活动 id 不能为空")
    private Long activityId;
    @NotBlank(message = "活动状态不能为空")
    private ActivityStatusEnum activityStatus;
    @NotNull(message = "奖品 id 不能为空")
    private Long prizeId;
    @NotBlank(message = "奖品状态不能为空")
    private ActivityPrizeEnum activityPrizeStatus;
    @NotEmpty(message = "用户 id 不能为空")
    private List<Long> usersId;
    @NotBlank(message = "用户状态不能为空")
    private ActivityUserEnum activityUserStatus;
}

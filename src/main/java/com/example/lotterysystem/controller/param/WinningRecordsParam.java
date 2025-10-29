package com.example.lotterysystem.controller.param;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class WinningRecordsParam {
    @NotNull(message = "活动id不能为空")
    private Long activityId;
    private Long prizedId;
}

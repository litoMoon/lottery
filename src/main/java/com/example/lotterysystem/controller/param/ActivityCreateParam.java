package com.example.lotterysystem.controller.param;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ActivityCreateParam implements Serializable {
    @NotBlank(message = "活动名称不能为空")
    private String activityName;
    @NotBlank(message = "活动描述不能为空")
    private String description;
    @Valid
    @NotEmpty(message = "ActivityPrizeListParam容器中数据不能为空")
    private List<ActivityPrizeListParam> prizeList;
    @Valid
    @NotEmpty(message = "ActivityUserListParam容器中数据不能为空")
    private List<ActivityUserListParam> userList;

}

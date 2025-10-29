package com.example.lotterysystem.dao.dataobject;

import com.example.lotterysystem.service.enums.ActivityUserEnum;
import lombok.Data;

@Data
public class ActivityUserDO {
    private Long activityId;
    private Long userId;
    private String userName;
    private ActivityUserEnum status;
}

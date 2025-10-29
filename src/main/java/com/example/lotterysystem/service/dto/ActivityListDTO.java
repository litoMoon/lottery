package com.example.lotterysystem.service.dto;

import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import lombok.Data;

import java.util.List;

@Data
public class ActivityListDTO {
    private Long activityId;
    private String activityName;
    private String description;
    private ActivityStatusEnum status;

    public Boolean valid() {
        return !status.name().equalsIgnoreCase(ActivityStatusEnum.ENDING.name());
    }
}

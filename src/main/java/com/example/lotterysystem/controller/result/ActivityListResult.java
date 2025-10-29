package com.example.lotterysystem.controller.result;

import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import lombok.Data;

import java.util.List;

@Data
public class ActivityListResult {
    private Long total;
    private List<ActivityInfo> records;
    @Data
    public static class ActivityInfo{
        private Long activityId;
        private String activityName;
        private String description;
        private Boolean valid;
    }

}

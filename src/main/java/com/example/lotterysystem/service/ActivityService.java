package com.example.lotterysystem.service;

import com.example.lotterysystem.controller.param.ActivityCreateParam;
import com.example.lotterysystem.controller.param.PageListParam;
import com.example.lotterysystem.controller.result.PrizeListResult;
import com.example.lotterysystem.service.dto.ActivityCreateDetailDTO;
import com.example.lotterysystem.service.dto.ActivityListDTO;
import com.example.lotterysystem.service.dto.PageListDTO;

public interface ActivityService {
    ActivityCreateDetailDTO activityCreate(ActivityCreateParam param);

    PageListDTO<ActivityListDTO> findActivityList(PageListParam param);

    ActivityCreateDetailDTO findActivityDetailInfo(Long activityId);

    void updateActivityInfoCache(Long activityId);

}

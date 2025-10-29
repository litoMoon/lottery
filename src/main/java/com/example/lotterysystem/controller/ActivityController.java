package com.example.lotterysystem.controller;

import com.example.lotterysystem.common.pojo.CommonResult;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.controller.param.ActivityCreateParam;
import com.example.lotterysystem.controller.param.PageListParam;
import com.example.lotterysystem.controller.result.ActivityCreateResult;
import com.example.lotterysystem.controller.result.ActivityDetailResult;
import com.example.lotterysystem.controller.result.ActivityListResult;
import com.example.lotterysystem.controller.result.PrizeListResult;
import com.example.lotterysystem.service.ActivityService;
import com.example.lotterysystem.service.dto.ActivityCreateDetailDTO;
import com.example.lotterysystem.service.dto.ActivityListDTO;
import com.example.lotterysystem.service.dto.PageListDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
public class ActivityController {
    /**
     * 活动创建
     */
    @Autowired
    ActivityService activity;

    @RequestMapping("/activity/create")
    public CommonResult<ActivityCreateResult> activityCreate(@Validated @RequestBody ActivityCreateParam param) {
        log.info("activityCreate ActivityCreateParam:{}", param);
        ActivityCreateDetailDTO activityCreateDetailDTO = activity.activityCreate(param);
        return CommonResult.success(ConvertUtil.convertToActivityCreateResult(activityCreateDetailDTO));
    }

    @RequestMapping("/activity/find-list")
    public CommonResult<ActivityListResult> findActivityList(PageListParam param) {
        log.info("findActivityList PageListParam:{}", param);
        PageListDTO<ActivityListDTO> activityListDTO = activity.findActivityList(param);
        return CommonResult.success(ConvertUtil.convertToActivityListResult(activityListDTO));
    }

    /**
     * 查询 redis 中整合的完整活动信息
     * @param activityId 活动ID
     * @return
     */
    @RequestMapping("/activity-detail/find")
    public CommonResult<ActivityDetailResult> findActivityDetailInfo(Long activityId) {
        log.info("findActivityDetailList activityId:{}", activityId);
        ActivityCreateDetailDTO detailDTO = activity.findActivityDetailInfo(activityId);
        return CommonResult.success(ConvertUtil.convertToActivityDetailResult(detailDTO));
    }


}

package com.example.lotterysystem.service.convertoperator.abstractbag;

import com.example.lotterysystem.dao.Mapper.ActivityMapper;
import com.example.lotterysystem.dao.dataobject.ActivityDO;
import com.example.lotterysystem.dao.dataobject.ActivityPrizeDO;
import com.example.lotterysystem.service.ActivityService;
import com.example.lotterysystem.service.dto.ConvertToAimStatus;
import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class ActivityConvertStatus extends ActivityTotal {
    @Autowired
    ActivityService activityService;
    @Autowired
    ActivityMapper activityMapper;

    @Override
    public int sequence() {
        return 2;
    }

    @Override
    public Boolean needConvert(ConvertToAimStatus convertToAimStatus) {
        //活动是否存在
        ActivityDO activityDO = activityMapper.selectActivityById(convertToAimStatus.getActivityId());
        List<ActivityPrizeDO> activityPrizeDOS = activityMapper.selectActivityPrizeById(convertToAimStatus.getActivityId());
        if (activityDO == null) {
            log.info("needConvert 活动不存在");
            return false;
        }
        //判断活动状态是否为已完成的状态
        if (activityDO.getStatus().name()
                .equalsIgnoreCase(ActivityStatusEnum.ENDING.name())) {
            return false;
        }
        //判断所有奖品的状态是否已修改
        for (ActivityPrizeDO apDO : activityPrizeDOS) {
            if (!apDO.getStatus().name()
                    .equalsIgnoreCase(ActivityPrizeEnum.END.name())) {
                //走到这里表示不是所有的奖品都已经被扭转状态
                return false;
            }
        }
        return true;
    }

    //进行状态的扭转
    @Override
    public Boolean convert(ConvertToAimStatus convertToAimStatus) {
        try {
            String targetStatus = convertToAimStatus.getActivityStatus().name();
            activityMapper.upDateInfoById(convertToAimStatus.getActivityId(), targetStatus);
            return true;
        } catch (Exception e) {
            log.info("convert 活动信息状态扭转失败:");
            return null;
        }


    }
}

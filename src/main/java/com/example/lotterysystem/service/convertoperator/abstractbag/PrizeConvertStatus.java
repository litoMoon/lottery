package com.example.lotterysystem.service.convertoperator.abstractbag;

import com.example.lotterysystem.dao.Mapper.ActivityMapper;
import com.example.lotterysystem.dao.Mapper.PrizeMapper;
import com.example.lotterysystem.dao.dataobject.ActivityPrizeDO;
import com.example.lotterysystem.dao.dataobject.PrizeDO;
import com.example.lotterysystem.service.dto.ConvertToAimStatus;
import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PrizeConvertStatus extends ActivityTotal {
    @Autowired
    ActivityMapper activityMapper;
    @Autowired
    PrizeMapper prizeMapper;

    @Override
    public int sequence() {
        return 1;
    }

    @Override
    public Boolean needConvert(ConvertToAimStatus convertToAimStatus) {
        Long activityId = convertToAimStatus.getActivityId();
        Long prizeId = convertToAimStatus.getPrizeId();
        ActivityPrizeEnum status = convertToAimStatus.getActivityPrizeStatus();
        if (activityId == null ||
                prizeId == null ||
                status == null
        ) return false;

        //根据id校验奖品是否存在
        ActivityPrizeDO activityPrizeDOS = activityMapper.batchSelectActivityPrizeInfo(activityId, convertToAimStatus.getPrizeId());
        if (activityPrizeDOS == null) return false;
        PrizeDO prizeDO = prizeMapper.findSinglePrizeById(activityPrizeDOS.getPrizeId());
        if (prizeDO == null) return false;

        //校验奖品的状态是否需要进行扭转
        if (activityPrizeDOS.getStatus().name()
                .equalsIgnoreCase(convertToAimStatus.getActivityPrizeStatus().name())) {
            return false;
        }
        return true;
    }

    @Override
    public Boolean convert(ConvertToAimStatus convertToAimStatus) {
        //进行奖品的状态扭转
        try {
            activityMapper.udDatePrizeInfo(convertToAimStatus.getActivityId(),
                    convertToAimStatus.getPrizeId(),
                    convertToAimStatus.getActivityPrizeStatus().name());
            return true;
        } catch (Exception e) {
            return false;
        }

    }
}

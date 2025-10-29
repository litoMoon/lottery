package com.example.lotterysystem.service.convertoperator.abstractbag;

import com.example.lotterysystem.dao.Mapper.ActivityMapper;
import com.example.lotterysystem.dao.dataobject.ActivityUserDO;
import com.example.lotterysystem.service.dto.ConvertToAimStatus;
import com.example.lotterysystem.service.enums.ActivityUserEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class UserConvertStatus extends ActivityTotal {
    @Autowired
    ActivityMapper activityMapper;

    @Override
    public int sequence() {
        return 1;
    }

    @Override
    public Boolean needConvert(ConvertToAimStatus convertToAimStatus) {
        Long activityId = convertToAimStatus.getActivityId();
        List<Long> ids = convertToAimStatus.getUsersId();
        ActivityUserEnum targetStatus = convertToAimStatus.getActivityUserStatus();
        if (activityId == null ||
                ids == null ||
                targetStatus == null) return false;
        //这里拿到了多个用户的信息
        List<ActivityUserDO> activityUserDOS = activityMapper.batchSelectActivityUsersById(activityId, ids);
        if (activityUserDOS == null) {
            return false;
        }
        for (ActivityUserDO users : activityUserDOS) {
            if (users.getStatus().name()
                    .equalsIgnoreCase(ActivityUserEnum.END.name())) {
                return false;
            }
        }
        return true;
    }

    @Override
    public Boolean convert(ConvertToAimStatus convertToAimStatus) {
        try {
            Long activityId = convertToAimStatus.getActivityId();
            List<Long> ids = convertToAimStatus.getUsersId();
            ActivityUserEnum targetStatus = convertToAimStatus.getActivityUserStatus();
            activityMapper.udDateUserInfo(activityId, ids, targetStatus.name());
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}

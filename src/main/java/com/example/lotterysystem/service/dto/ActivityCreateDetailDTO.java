package com.example.lotterysystem.service.dto;

import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import com.example.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import com.example.lotterysystem.service.enums.ActivityUserEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

//整合放到 redis 中的数据
@Data
public class ActivityCreateDetailDTO {
    //活动信息
    private Long activityId;
    private String activityName;
    private String description;
    private ActivityStatusEnum status;

    public Boolean valid() {
        return status.equals(ActivityStatusEnum.RUNNING);
    }

    //奖品信息
    private List<ActivityPrizeDTO> activityPrizeDTOList;
    //人员信息
    private List<ActivityUserDTO> activityUserDTOList;

    @Data
    public static class ActivityPrizeDTO {
        private String description;
        private String imageUrl;
        private BigDecimal price;
        private String name;
        private Long prizeId;
        private Long prizeAmount;
        private ActivityPrizeTiersEnum prizeTiers;
        private ActivityPrizeEnum status;

        public Boolean valid() {
            return status.equals(ActivityPrizeEnum.INIT);
        }
    }

    @Data
    public static class ActivityUserDTO {
        private Long userId;
        private String userName;
        private ActivityUserEnum status;

        public Boolean valid() {
            return status.equals(ActivityUserEnum.INIT);
        }
    }
}

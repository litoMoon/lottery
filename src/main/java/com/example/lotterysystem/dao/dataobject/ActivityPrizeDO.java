package com.example.lotterysystem.dao.dataobject;

import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import com.example.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import lombok.Data;


@Data
public class ActivityPrizeDO {
    private Long activityId;
    private Long prizeId;
    private Long prizeAmount;
    private ActivityPrizeTiersEnum prizeTiers;
    private ActivityPrizeEnum status;
}

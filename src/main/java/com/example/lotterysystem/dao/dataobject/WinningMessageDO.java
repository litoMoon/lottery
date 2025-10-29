package com.example.lotterysystem.dao.dataobject;

import com.example.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import lombok.Data;

import java.util.Date;

@Data
public class WinningMessageDO {
    private Long activityId;
    private String activityName;
    private Long prizeId;
    private String prizeName;
    private ActivityPrizeTiersEnum prizeTier;
    private String winnerEmail;
    private Long winnerId;
    private String winnerName;
    private Encrypt winnerPhoneNumber;
    private Date winningTime;

}

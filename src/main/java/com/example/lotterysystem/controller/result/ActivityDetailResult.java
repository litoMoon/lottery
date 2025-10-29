package com.example.lotterysystem.controller.result;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ActivityDetailResult implements Serializable {
    //活动信息
    private Long activityId;
    private String activityName;
    private String description;
    private Boolean valid;//到时候可以直接通过 valid 方法就可以返回当前的状态
    //奖品信息
    private List<PrizeDTO> prizes;
    //人员信息
    private List<UserDTO> users;
    @Data
    public static class PrizeDTO{
        private String description;
        private String imageUrl;
        private BigDecimal price;
        private String name;
        private Long prizeId;
        private Long prizeAmount;
        private String prizeTierName;
        private Boolean valid;
    }
    @Data
    public static class UserDTO {
        private Long userId;
        private String userName;
        private Boolean valid;
    }

}

package com.example.lotterysystem.service.enums;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityPrizeEnum {
    INIT(1, "初始化"),
    END(2, "被抽中");

    private Integer code;
    private String desc;

    public static ActivityPrizeEnum forName(String name) {
        for (ActivityPrizeEnum activityPrizeEnum : ActivityPrizeEnum.values()) {
            if (activityPrizeEnum.name().equalsIgnoreCase(name)) {
                return activityPrizeEnum;
            }
        }
        return null;
    }
}

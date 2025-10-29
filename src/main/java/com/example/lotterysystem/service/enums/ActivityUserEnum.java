package com.example.lotterysystem.service.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ActivityUserEnum {
    INIT(1, "初始化"),
    END(2, "被抽中");

    private Integer code;
    private String desc;

    public static ActivityUserEnum forName(String name) {
        for (ActivityUserEnum activityUserEnum : ActivityUserEnum.values()) {
            if (activityUserEnum.name().equalsIgnoreCase(name)) {
                return activityUserEnum;
            }
        }
        return null;
    }
}

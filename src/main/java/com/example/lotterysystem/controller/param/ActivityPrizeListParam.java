package com.example.lotterysystem.controller.param;

import lombok.Data;

@Data
public class ActivityPrizeListParam {
    private Long prizeId;
    private Long prizeAmount;
    private String prizeTiers;
}

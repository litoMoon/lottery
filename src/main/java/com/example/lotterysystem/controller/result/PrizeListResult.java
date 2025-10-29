package com.example.lotterysystem.controller.result;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PrizeListResult {
    private Long total;
    //这里为了方便复用，将整个类型都设置为泛型
    private List<PrizeInfo> records;
    @Data
    public static class PrizeInfo{
        private Long prizeId;
        private String description;
        private String imageUrl;
        private BigDecimal price;
        private String name;
    }
}

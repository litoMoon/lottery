package com.example.lotterysystem.service.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class PrizeListDTO {
    private Long prizeId;
    private String description;
    private String imageUrl;
    private BigDecimal price;
    private String name;
}

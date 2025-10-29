package com.example.lotterysystem.service.dto;

import com.example.lotterysystem.dao.dataobject.PrizeDO;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PageListDTO<T> {
    private Long total;
    private List<T> records;

}

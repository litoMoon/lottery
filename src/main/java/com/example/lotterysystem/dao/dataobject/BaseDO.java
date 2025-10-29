package com.example.lotterysystem.dao.dataobject;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

@Data
public class BaseDO implements Serializable {
    private Long id;
    private LocalDate gmtCreate;
    private LocalDate gmtModified;

}

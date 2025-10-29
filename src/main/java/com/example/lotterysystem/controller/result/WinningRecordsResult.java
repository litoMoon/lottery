package com.example.lotterysystem.controller.result;

import lombok.Data;
import org.apache.ibatis.annotations.Delete;

import java.io.Serializable;
import java.util.Date;

@Data
public class WinningRecordsResult implements Serializable {
    private Long winnerId;
    private String winnerName;
    private String prizeName;
    private String prizeTier;
    private Date winningTime;
}

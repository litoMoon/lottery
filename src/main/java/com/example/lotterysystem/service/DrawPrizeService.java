package com.example.lotterysystem.service;

import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.controller.param.WinningRecordsParam;
import com.example.lotterysystem.service.dto.WinningRecordsDTO;

import java.util.List;

public interface DrawPrizeService {
    void drawPrize(DrawPrizeParam param);

    Boolean checkDrawPrizeValid(DrawPrizeParam param);

    void messageFallDatabase(DrawPrizeParam param);

    List<WinningRecordsDTO> getWinningRecords(WinningRecordsParam param);
}

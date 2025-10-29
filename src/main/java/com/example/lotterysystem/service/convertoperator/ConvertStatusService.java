package com.example.lotterysystem.service.convertoperator;

import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.service.dto.ConvertToAimStatus;

public interface ConvertStatusService {

    void handlerConvertStatus(ConvertToAimStatus convertToAimStatus);

    void rollbackInfo(ConvertToAimStatus convertToAimStatus);

    boolean winnerMessageNeedToRollback(DrawPrizeParam param);

    void winnerMessageRollbackInfo(Long activityId, Long prizeId);

    boolean needToRollback(DrawPrizeParam param);
}

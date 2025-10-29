package com.example.lotterysystem.controller;

import com.example.lotterysystem.common.pojo.CommonResult;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.common.utils.JacksonUtil;
import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.controller.param.WinningRecordsParam;
import com.example.lotterysystem.controller.result.WinningRecordsResult;
import com.example.lotterysystem.service.DrawPrizeService;
import com.example.lotterysystem.service.dto.WinningRecordsDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Slf4j
@RestController
public class DrawPrizeController {
    /**
     * @param param 接收前端发来的中奖信息
     * @return
     */
    @Autowired
    DrawPrizeService drawPrizeService;

    @RequestMapping("/draw-prize")
    public CommonResult<Boolean> drawPrize(@Validated @RequestBody DrawPrizeParam param) {
        log.info("抽奖信息:{}", JacksonUtil.writeValueAsString(param));
        drawPrizeService.drawPrize(param);
        return CommonResult.success(true);
    }

    @RequestMapping("/winning-records/show")
    public CommonResult<List<WinningRecordsResult>> getWinningRecords(@Validated @RequestBody WinningRecordsParam param) {
        log.info("getWinningRecords WinningRecordsParam:{}", JacksonUtil.writeValueAsString(param));
        List<WinningRecordsDTO> winningRecordsDTOS = drawPrizeService.getWinningRecords(param);
        return CommonResult.success(ConvertUtil.convertToWinningRecordsResult(winningRecordsDTOS));
    }

}

package com.example.lotterysystem;

import com.example.lotterysystem.common.pojo.CommonResult;
import com.example.lotterysystem.controller.DrawPrizeController;
import com.example.lotterysystem.controller.param.WinningRecordsParam;
import com.example.lotterysystem.controller.result.WinningRecordsResult;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
@Slf4j
@SpringBootTest
public class GetWinningMessageTest {
    @Autowired
    DrawPrizeController drawPrizeController;
    @Test
    void getWinningMessageTest(){
        WinningRecordsParam param=new WinningRecordsParam();
        param.setActivityId(10L);
        //param.setPrized(4L);
        CommonResult<List<WinningRecordsResult>> winningRecords = drawPrizeController.getWinningRecords(param);
        List<WinningRecordsResult> winnerInfos=winningRecords.getData();
        for (WinningRecordsResult message:winnerInfos) {
            //获胜者_奖品名称_奖品等级
            log.info("获奖信息:"+message.getWinnerName()+"_"+message.getPrizeName()+"_"+message.getPrizeTier());
        }

    }
}

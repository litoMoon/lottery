package com.example.lotterysystem;

import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.service.DrawPrizeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@SpringBootTest
public class ConvertInfoTest {
    @Autowired
    DrawPrizeService drawPrizeService;
    @Test
    void StatusConvertTest(){
        DrawPrizeParam param=new DrawPrizeParam();
        param.setActivityId(2L);
        param.setPrizeId(2L);
        param.setPrizeTiers("FIRST");
        param.setWinningTime(new Date());
        List<DrawPrizeParam.Winner> winners=new ArrayList<>();
        DrawPrizeParam.Winner winner=new DrawPrizeParam.Winner();
        winner.setUserId(42L);
        winner.setUserName("zhangsan");
        winners.add(winner);
        param.setWinnerList(winners);

        //向消息队列发送消息--后消息队列会分配给相应的队列
        drawPrizeService.drawPrize(param);
    }
}

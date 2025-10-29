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
public class SaveMessageTest {
    @Autowired
    DrawPrizeService drawPrizeService;
    @Test
    public void saveMessageTest(){
        DrawPrizeParam param=new DrawPrizeParam();
        param.setActivityId(2L);
        param.setPrizeId(3L);
        param.setPrizeTiers("SECOND");
        param.setWinningTime(new Date());
        List<DrawPrizeParam.Winner> winners=new ArrayList<>();
        DrawPrizeParam.Winner winner=new DrawPrizeParam.Winner();
        winner.setUserId(43L);
        winner.setUserName("lisi");
        winners.add(winner);
        param.setWinnerList(winners);

        //向消息队列发送消息--后消息队列会分配给相应的队列
        drawPrizeService.drawPrize(param);
    }

}

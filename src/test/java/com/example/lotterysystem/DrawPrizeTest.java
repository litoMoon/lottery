package com.example.lotterysystem;

import com.example.lotterysystem.controller.param.ActivityUserListParam;
import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.service.impl.DrawPrizeServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@SpringBootTest
public class DrawPrizeTest {
    /**
     * 用来测试回滚的方法
     */
    @Autowired
    DrawPrizeServiceImpl drawPrizeService;
    @Test
    public void sendMessageTest1(){
        DrawPrizeParam param=new DrawPrizeParam();
        param.setActivityId(5L);
        param.setPrizeId(3L);
        param.setPrizeTiers("一等奖");
        param.setWinningTime(new Date());
        List<DrawPrizeParam.Winner> winnerList=new ArrayList<>();
        DrawPrizeParam.Winner user1=new DrawPrizeParam.Winner();
        user1.setUserId(45L);
        user1.setUserName("小美");
        winnerList.add(user1);
        param.setWinnerList(winnerList);
        drawPrizeService.drawPrize(param);

    }
    @Test
    public void sendMessageTest2(){
        DrawPrizeParam param=new DrawPrizeParam();
        param.setActivityId(6L);
        param.setPrizeId(4L);
        param.setPrizeTiers("二等奖");
        param.setWinningTime(new Date());
        List<DrawPrizeParam.Winner> winnerList=new ArrayList<>();
        DrawPrizeParam.Winner user1=new DrawPrizeParam.Winner();
        user1.setUserId(45L);
        user1.setUserName("小美");
        winnerList.add(user1);
        DrawPrizeParam.Winner user2=new DrawPrizeParam.Winner();
        user2.setUserId(49L);
        user2.setUserName("小明");
        winnerList.add(user2);
        param.setWinnerList(winnerList);
        drawPrizeService.drawPrize(param);

    }

    @Test
    public void sendMessageTest3(){
        DrawPrizeParam param=new DrawPrizeParam();
        param.setActivityId(10L);
        param.setPrizeId(4L);
        param.setPrizeTiers("二等奖");
        param.setWinningTime(new Date());
        List<DrawPrizeParam.Winner> winnerList=new ArrayList<>();
        DrawPrizeParam.Winner user1=new DrawPrizeParam.Winner();
        user1.setUserId(45L);
        user1.setUserName("小美");
        winnerList.add(user1);
        param.setWinnerList(winnerList);
        drawPrizeService.drawPrize(param);

    }

}

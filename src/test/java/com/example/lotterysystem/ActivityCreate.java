package com.example.lotterysystem;

import com.example.lotterysystem.controller.param.ActivityCreateParam;
import com.example.lotterysystem.controller.param.ActivityPrizeListParam;
import com.example.lotterysystem.controller.param.ActivityUserListParam;
import com.example.lotterysystem.service.ActivityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
public class ActivityCreate {
    @Autowired
    ActivityService activityService;
    @Test
    void activityCreate(){
        ActivityCreateParam param=new ActivityCreateParam();
        param.setActivityName("测试回滚");
        param.setDescription("测试回滚");
        List<ActivityPrizeListParam> prizes=new ArrayList<>();
        ActivityPrizeListParam prizeListParam=new ActivityPrizeListParam();
        prizeListParam.setPrizeId(3L);
        prizeListParam.setPrizeAmount(1L);
        prizeListParam.setPrizeTiers("FIRST");
        prizes.add(prizeListParam);
        param.setPrizeList(prizes);
        List<ActivityUserListParam> users=new ArrayList<>();
        ActivityUserListParam userListParam=new ActivityUserListParam();
        userListParam.setUserId(45L);
        userListParam.setUserName("小美");
        users.add(userListParam);
        param.setUserList(users);
        activityService.activityCreate(param);
    }
    @Test
    void activityCreate2(){
        ActivityCreateParam param=new ActivityCreateParam();
        param.setActivityName("测试回滚2");
        param.setDescription("测试回滚2");
        List<ActivityPrizeListParam> prizes=new ArrayList<>();
        ActivityPrizeListParam prizeListParam=new ActivityPrizeListParam();
        prizeListParam.setPrizeId(4L);
        prizeListParam.setPrizeAmount(2L);
        prizeListParam.setPrizeTiers("SECOND");
        prizes.add(prizeListParam);
        param.setPrizeList(prizes);
        List<ActivityUserListParam> users=new ArrayList<>();
        ActivityUserListParam userListParam=new ActivityUserListParam();
        userListParam.setUserId(45L);
        userListParam.setUserName("小美");
        ActivityUserListParam userListParam1=new ActivityUserListParam();
        userListParam1.setUserId(49L);
        userListParam1.setUserName("小明");
        users.add(userListParam);
        users.add(userListParam1);
        param.setUserList(users);
        activityService.activityCreate(param);
    }
    @Test
    void activityCreate3(){
        ActivityCreateParam param=new ActivityCreateParam();
        param.setActivityName("测试回滚3");
        param.setDescription("测试回滚3");
        List<ActivityPrizeListParam> prizes=new ArrayList<>();
        ActivityPrizeListParam prizeListParam=new ActivityPrizeListParam();
        prizeListParam.setPrizeId(4L);
        prizeListParam.setPrizeAmount(1L);
        prizeListParam.setPrizeTiers("SECOND");
        prizes.add(prizeListParam);
        ActivityPrizeListParam prizeListPara2=new ActivityPrizeListParam();
        prizeListPara2.setPrizeId(5L);
        prizeListPara2.setPrizeAmount(1L);
        prizeListPara2.setPrizeTiers("FIRST");
        prizes.add(prizeListPara2);
        param.setPrizeList(prizes);
        List<ActivityUserListParam> users=new ArrayList<>();
        ActivityUserListParam userListParam=new ActivityUserListParam();
        userListParam.setUserId(45L);
        userListParam.setUserName("小美");
        ActivityUserListParam userListParam1=new ActivityUserListParam();
        userListParam1.setUserId(49L);
        userListParam1.setUserName("小明");
        users.add(userListParam);
        users.add(userListParam1);
        param.setUserList(users);
        activityService.activityCreate(param);
    }
}

package com.example.lotterysystem.service.mq;

import cn.hutool.core.date.DateUtil;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.JacksonUtil;
import com.example.lotterysystem.common.utils.MailUtil;
import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.dao.Mapper.ActivityMapper;
import com.example.lotterysystem.dao.dataobject.WinningMessageDO;
import com.example.lotterysystem.service.ActivityService;
import com.example.lotterysystem.service.DrawPrizeService;
import com.example.lotterysystem.service.dto.ConvertToAimStatus;
import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import com.example.lotterysystem.service.enums.ActivityUserEnum;
import com.example.lotterysystem.service.convertoperator.ConvertStatusService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.example.lotterysystem.common.config.DirectRabbitConfig.QUEUE_NAME;

@Component
@Slf4j
//代表监听那个队列，因为队列和交换机是由 key 连接起来的，所以说当交换机给队列放入消息之后，这边这个队列是可以收到的
@RabbitListener(queues = QUEUE_NAME)
public class MqReceiver {
    @Autowired
    DrawPrizeService drawPrizeService;
    @Autowired
    ConvertStatusService convertStatusService;
    @Autowired
    ActivityMapper activityMapper;
    @Autowired
    ActivityService activityService;
    @Autowired
    MailUtil mailUtil;
    @Autowired
    private ThreadPoolTaskExecutor asyncServiceExecutor;

    /**
     * 接收到消息队列发来的消息并进行处理
     *
     * @param message
     */
    @SneakyThrows
    @RabbitHandler
    public void process(Map<String, String> message) {
        //成功接收到队列里的消息
        log.info("MQ 成功接收到消息,message:{}", JacksonUtil.writeValueAsString(message));
        String messageData = message.get("messageData");
        //param中存放的就是中奖者们的消息
        DrawPrizeParam param = JacksonUtil.readeValue(messageData, DrawPrizeParam.class);
        //处理抽奖流程
        try {
            //校验抽奖请求是否有效
            if (!drawPrizeService.checkDrawPrizeValid(param)) {
                return;
            }
            //状态扭转处理(代码非常非常重要！！！！)--责任链设计模式＋策略模式
            convertStatus(param);
            //保存中奖者名单--此时已经扭转了活动相关的状态
            saveWinningMessage(param);
            //通知中奖者--方式有邮箱＋短信
            adviceUsers(param);
        } catch (ServiceException e) {
            log.info("MQ 处理流程异常 ServiceException:{}", e.getMsg(), e);
            rollback(param);
            throw e;
        } catch (Exception e) {
            log.info("MQ 处理流程异常 ServiceException:{}", e.getMessage(), e);
            rollback(param);
            throw e;
        }

        //如果发生异常，需要保证事务一致性（回滚），抛出异常提醒 mq
    }

    private void rollback(DrawPrizeParam param) {
        //活动、人员、奖品状态
        if (!needToRollback(param)) {
            return;
        }
        rollbackInfo(param);
        //保存信息的状态
        if (!winnerMessageNeedToRollback(param)) {
            return;
        }
        winnerMessageRollbackInfo(param);
        activityService.updateActivityInfoCache(param.getActivityId());
    }


    /**
     * 回滚整个活动信息在缓存中的数据
     *
     * @param param
     */
    private void winnerMessageRollbackInfo(DrawPrizeParam param) {
        convertStatusService.winnerMessageRollbackInfo(param.getActivityId(), param.getPrizeId());
    }

    /**
     * 判断是否需要回滚整个活动信息在缓存中的数据
     *
     * @param param
     * @return
     */
    private boolean winnerMessageNeedToRollback(DrawPrizeParam param) {
        return convertStatusService.winnerMessageNeedToRollback(param);
    }

    /**
     * 回滚单条中奖记录
     *
     * @param param
     */
    private void rollbackInfo(DrawPrizeParam param) {
        ConvertToAimStatus convertToAimStatus = new ConvertToAimStatus();
        convertToAimStatus.setActivityId(param.getActivityId());
        convertToAimStatus.setActivityStatus(ActivityStatusEnum.RUNNING);
        convertToAimStatus.setPrizeId(param.getPrizeId());
        convertToAimStatus.setActivityPrizeStatus(ActivityPrizeEnum.INIT);
        convertToAimStatus.setUsersId(param.getWinnerList()
                .stream()
                .map(DrawPrizeParam.Winner::getUserId)
                .collect(Collectors.toList()));
        convertToAimStatus.setActivityUserStatus(ActivityUserEnum.INIT);

        convertStatusService.rollbackInfo(convertToAimStatus);
    }

    /**
     * 判断是否需要回滚单条的中奖记录
     * 因为人员和奖品是在一个事务中，在最初保存的时候就已经做了本地事务的保障
     *
     * @param param
     * @return
     */
    private boolean needToRollback(DrawPrizeParam param) {
        return convertStatusService.needToRollback(param);
    }

    private void adviceUsers(DrawPrizeParam param) {
        List<Long> winnerIds = param.getWinnerList().stream().map(DrawPrizeParam.Winner::getUserId).toList();
        List<WinningMessageDO> winningMessage = activityMapper.selectWinnersInfo(param.getActivityId(), winnerIds);

        //短信验证码现在已经获取不了，配置然后注入，直接使用方法，如下：此时的短信和邮箱就是并发执行的
        asyncServiceExecutor.execute(() -> pushWinningList(winningMessage));
//        asyncServiceExecutor.execute(() -> sendMessage(winningMessage));
    }

    /**
     * 发送邮箱通知中奖者
     *
     * @param winningMessage
     */
    private void pushWinningList(List<WinningMessageDO> winningMessage) {
        if (CollectionUtils.isEmpty(winningMessage)) {
            log.warn("中奖者名单为空！");
            return;
        }
        winningMessage.forEach(user -> {
            String context = "Hi，" + user.getWinnerName() + "。恭喜你在"
                    + user.getActivityName() + "活动中，获得"
                    + user.getPrizeTier().name() + "，获奖时间为"
                    + DateUtil.formatTime(user.getWinningTime()) + "，请尽快领取您的奖励！";
            mailUtil.sendSampleMail(user.getWinnerEmail(), "中奖通知", context);


        });
    }

    /**
     * 保存单条的中奖信息在数据 winning-record 表中
     *
     * @param param
     */
    private void saveWinningMessage(DrawPrizeParam param) {
        //信息落库
        drawPrizeService.messageFallDatabase(param);
    }

    /**
     * 进行状态扭转的前期准备
     *
     * @param param
     */
    private void convertStatus(DrawPrizeParam param) {
        ConvertToAimStatus convertToAimStatus = new ConvertToAimStatus();
        convertToAimStatus.setActivityId(param.getActivityId());
        convertToAimStatus.setActivityStatus(ActivityStatusEnum.ENDING);
        convertToAimStatus.setPrizeId(param.getPrizeId());
        convertToAimStatus.setActivityPrizeStatus(ActivityPrizeEnum.END);
        convertToAimStatus.setUsersId(param.getWinnerList().stream()
                .map(DrawPrizeParam.Winner::getUserId)
                .collect(Collectors.toList()));
        convertToAimStatus.setActivityUserStatus(ActivityUserEnum.END);
        convertStatusService.handlerConvertStatus(convertToAimStatus);

    }

}

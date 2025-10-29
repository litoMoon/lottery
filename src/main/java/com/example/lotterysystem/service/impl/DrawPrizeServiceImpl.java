package com.example.lotterysystem.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.common.utils.JacksonUtil;
import com.example.lotterysystem.common.utils.RedisUtil;
import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.controller.param.WinningRecordsParam;
import com.example.lotterysystem.dao.Mapper.ActivityMapper;
import com.example.lotterysystem.dao.Mapper.PrizeMapper;
import com.example.lotterysystem.dao.Mapper.UserMapper;
import com.example.lotterysystem.dao.dataobject.*;
import com.example.lotterysystem.service.DrawPrizeService;
import com.example.lotterysystem.service.dto.ConvertToAimStatus;
import com.example.lotterysystem.service.dto.WinningRecordsDTO;
import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.CollectionUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static com.example.lotterysystem.common.config.DirectRabbitConfig.EXCHANGE_NAME;
import static com.example.lotterysystem.common.config.DirectRabbitConfig.ROUTING;

@Slf4j
@Service
public class DrawPrizeServiceImpl implements DrawPrizeService {
    @Autowired
    RabbitTemplate rabbitTemplate;
    @Autowired
    ActivityMapper activityMapper;
    @Autowired
    UserMapper userMapper;
    @Autowired
    PrizeMapper prizeMapper;
    @Autowired
    RedisUtil redisUtil;
    private final Long TIMEOUT = 5 * 60 * 1000L;
    private final String WINNERS_SAVE_PREFIX = "WINNERS_MESSAGE_";//--活动id和奖品id与其拼接为key

    /**
     * 收到前端发送的中奖记录信息，将消息发送至消息队列，并及时返回
     *
     * @param param
     */
    @Override
    public void drawPrize(DrawPrizeParam param) {
        //将中奖信息发送至 mq 进行异步处理
        Map<String, String> map = new HashMap<>();
        map.put("messageId", String.valueOf(UUID.randomUUID()));//生成 ID
        map.put("messageData", JacksonUtil.writeValueAsString(param));
        map.put("createTime", LocalDateTime.now()
                .format((DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
        //发消息，交换机，队列，消息体
        rabbitTemplate.convertAndSend(EXCHANGE_NAME, ROUTING, map);//转换和发送，会先将消息转换为 json 在发送
        log.info("mq消息发送成功:{}", JacksonUtil.writeValueAsString(map));
    }

    /**
     * 校验中奖信息的有效性
     *
     * @param param
     */
    @Override
    public Boolean checkDrawPrizeValid(DrawPrizeParam param) {
        //校验活动是否存在、校验奖品是否存在
        ActivityDO activityDO = activityMapper.selectActivityById(param.getActivityId());
        ActivityPrizeDO apDO = activityMapper.selectExistByPrizeIdAndActivityId(param.getPrizeId(), param.getActivityId());
        if (activityDO == null || apDO == null) {
            //如果查询到的数据为 null 说明活动不存在
            log.info("校验抽奖请求失败！失败原因:{}",
                    ServiceErrorCodeConstants.ACTIVITY_OR_PRIZE_IS_EMPTY.getMassage());
            return false;
        }
        //活动是否有效
        if (activityDO.getStatus().name().equalsIgnoreCase(ActivityStatusEnum.ENDING.name())) {
            log.info("校验抽奖请求失败！失败原因:{}",
                    ServiceErrorCodeConstants.ACTIVITY_IS_NOT_VALID.getMassage());
            return false;
        }
        //奖品是否有效
        if (apDO.getStatus().name().equalsIgnoreCase(ActivityPrizeEnum.END.name())) {
            log.info("校验抽奖请求失败！失败原因:{}",
                    ServiceErrorCodeConstants.ACTIVITY_PRIZE_IS_NOT_VALID.getMassage());
            return false;
        }
        //校验中奖者列表和奖品的数量是否一致
        if (apDO.getPrizeAmount() != param.getWinnerList().size()) {
            log.info("校验抽奖请求失败！失败原因:{}",
                    ServiceErrorCodeConstants.ACTIVITY_PRIZE_USER_NOT_EQUALS.getMassage());
            return false;
        }
        return true;
    }

    @Override
    public void messageFallDatabase(DrawPrizeParam param) {

        //在构造对象之前需要活动表，活动关联的人员表，活动关联的奖品表，奖品信息表
        //查询活动信息
        ActivityDO activityDO = activityMapper.selectActivityById(param.getActivityId());
        //查询活动关联的奖品信息
        ActivityPrizeDO activityPrizeDO = activityMapper.batchSelectActivityPrizeInfo(param.getActivityId(), param.getPrizeId());
        //查询奖品表
        PrizeDO prizeDO = prizeMapper.selectPrizeInfoByPrizeId(activityPrizeDO.getPrizeId());
        //查询活动关联的人员信息
        //将人员信息的id抽取出来构成一个列表
        List<Long> ids = param.getWinnerList().stream().map(DrawPrizeParam.Winner::getUserId).toList();
        List<UserDO> userDOS = userMapper.selectUserInfoByUserIds(ids);
        List<WinningMessageDO> messageDOS = new ArrayList<>();
        for (UserDO user : userDOS) {
            WinningMessageDO winningMessageDO = new WinningMessageDO();
            winningMessageDO.setActivityId(param.getActivityId());
            winningMessageDO.setActivityName(activityDO.getActivityName());
            winningMessageDO.setPrizeId(param.getPrizeId());
            winningMessageDO.setPrizeName(prizeDO.getName());
            winningMessageDO.setPrizeTier(activityPrizeDO.getPrizeTiers());
            winningMessageDO.setWinnerEmail(user.getEmail());
            winningMessageDO.setWinnerId(user.getId());
            winningMessageDO.setWinnerName(user.getUserName());
            winningMessageDO.setWinnerPhoneNumber(user.getPhoneNumber());
            winningMessageDO.setWinningTime(param.getWinningTime());
            messageDOS.add(winningMessageDO);
            try {
                activityMapper.batchInsertWinnerMessage(winningMessageDO);
            } catch (Exception e) {
                log.info("获胜记录落库失败！", e);
                throw new ServiceException(ServiceErrorCodeConstants.WINNER_MESSAGE_FALL_DATABASE_ERROR);
            }

        }
        //上面已经落库完毕--此时需要将数据存放进入 redis 中
        cacheWinningMessage(param.getActivityId() + "_" + param.getPrizeId(), messageDOS);

        if (activityDO.getStatus().name().equalsIgnoreCase(ActivityStatusEnum.ENDING.name())) {
            List<WinningMessageDO> messageDOList = activityMapper.selectTotalWinnerMessage(param.getActivityId());
            cacheWinningMessage(String.valueOf(activityDO.getId()), messageDOList);
        }
    }

    @Override
    public List<WinningRecordsDTO> getWinningRecords(WinningRecordsParam param) {
        //先从缓存中获取数据
        String key = null == param.getPrizedId() ?
                String.valueOf(param.getActivityId()) :
                param.getActivityId() + "_" + param.getPrizedId();
        //从缓存中拿数据
        List<WinningMessageDO> winningMessage = getWinningMessage(key);
        if (!CollectionUtil.isEmpty(winningMessage)) {
            return ConvertUtil.convertToWinningRecordsDTO(winningMessage);
        }
        //缓存中不存在，查表
        winningMessage = activityMapper.selectWinningRecords(param.getActivityId(), param.getPrizedId());
        if (!CollectionUtil.isEmpty(winningMessage)) {
            //查表后重新记录进缓存，方便下次查用
            cacheWinningMessage(key, winningMessage);
            return ConvertUtil.convertToWinningRecordsDTO(winningMessage);
        }
        return Arrays.asList();

    }


    public void cacheWinningMessage(String key, List<WinningMessageDO> value) {
        if (key == null) return;
        try {
            key = WINNERS_SAVE_PREFIX + key;
            String keepValue = JacksonUtil.writeValueAsString(value);
            //将总的数据放入redis中
            redisUtil.set(key, keepValue, TIMEOUT);
        } catch (Exception e) {
            log.warn("缓存单个中奖数据失败");
        }
    }


    public List<WinningMessageDO> getWinningMessage(String key) {
        try {
            String s = redisUtil.get(WINNERS_SAVE_PREFIX + key);
            return JacksonUtil.readeListValue(s, WinningMessageDO.class);
        } catch (Exception e) {
            log.warn("获取总的中奖数据失败");
            return Arrays.asList();
        }
    }
}

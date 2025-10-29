package com.example.lotterysystem.service.convertoperator.impl;

import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.RedisUtil;
import com.example.lotterysystem.controller.param.DrawPrizeParam;
import com.example.lotterysystem.dao.Mapper.ActivityMapper;
import com.example.lotterysystem.dao.dataobject.ActivityPrizeDO;
import com.example.lotterysystem.service.ActivityService;
import com.example.lotterysystem.service.dto.ConvertToAimStatus;
import com.example.lotterysystem.service.convertoperator.ConvertStatusService;
import com.example.lotterysystem.service.convertoperator.abstractbag.ActivityTotal;
import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

@Slf4j
@Service
public class ConvertStatusServiceImpl implements ConvertStatusService {
    @Autowired
    private final Map<String, ActivityTotal> map=new HashMap<>();
    @Autowired
    ActivityService activityService;
    @Autowired
    ActivityMapper activityMapper;
    @Autowired
    RedisUtil redisUtil;

    //这里添加了事务，在 HandlerConvertStatus 中一个方法就是一个事务
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void handlerConvertStatus(ConvertToAimStatus convertToAimStatus) {
        if(convertToAimStatus==null || convertToAimStatus.getActivityId()==null){
            log.warn("HandlerConvertStatus 需要转换的消息ConvertToAimStatus或者活动id为空");
            return ;
        }
        Boolean update=false;
        //这个是需要进行修改的 map
        Map<String,ActivityTotal> currMap=new HashMap<>(map);
        //扭转与活动信息相依赖的一些其他信息
        update=processConvertStatus(convertToAimStatus,currMap,1);
        //扭转活动信息
        update=processConvertStatus(convertToAimStatus,currMap,2) || update;
        if(update){
            //更新 redis 中的数据---状态扭转后更新 redis 中的数据
            activityService.updateActivityInfoCache(convertToAimStatus.getActivityId());
        }

    }

    /**
     * 扭转单条活动记录
     * @param convertToAimStatus 目标状态
     */
    @Override
    public void rollbackInfo(ConvertToAimStatus convertToAimStatus) {
        //将他们所有的状态进行扭转
        for (ActivityTotal operator:map.values()) {
            operator.convert(convertToAimStatus);
        }
    }

    /**
     * 判断是否需要扭转整个活动信息
     * @param param
     * @return
     */
    @Override
    public boolean winnerMessageNeedToRollback(DrawPrizeParam param) {
       int count= activityMapper.selectWinnerMessageCount(param.getActivityId(),param.getPrizeId());
        return count>=1;
    }

    /**
     * 扭转整个活动信息的状态
     * @param activityId
     * @param prizeId
     */
    @Override
    public void winnerMessageRollbackInfo(Long activityId,Long prizeId) {
        //回转已经保存的数据
        if(activityId==null){
            log.info("要删除的活动id为空");
        }
        //删除的是 winning_record 表中的数据
        activityMapper.deleteWinnerMessageInfo(activityId,prizeId);
        //删除缓存中的数据
        if(prizeId!=null){
            deleteWinningRecords(activityId+"_"+prizeId);
        }
        deleteWinningRecords(String.valueOf(activityId));
    }

    /**
     * 通过查询 prizeId 和 activityId 查询出对应的信息，然后看状态是否已经扭转
     * @param param 需要被判断的目标人物
     * @return
     */
    @Override
    public boolean needToRollback(DrawPrizeParam param) {
        Long prizeId=param.getPrizeId();
        ActivityPrizeDO activityPrizeDO = activityMapper.selectExistByPrizeIdAndActivityId(prizeId, param.getActivityId());
        return activityPrizeDO.getStatus().name().equalsIgnoreCase(ActivityPrizeEnum.END.name());
    }

    /**
     * 扭转整个活动状态的步骤之一--删除缓存中的整个中奖信息
     * @param curKey
     */
    private void deleteWinningRecords(String curKey) {
        String key="";
        try{
            key="WINNERS_MESSAGE_"+curKey;
            if(redisUtil.hasKey("WINNERS_MESSAGE_"+key)){
                redisUtil.del("WINNERS_MESSAGE_"+key);
            }
        }catch (Exception e){
            log.error("删除中奖记录缓存异常,key:{}",key);
        }

    }

    /**
     * 执行扭转
     * @param convertToAimStatus 目标状态
     * @param map 目标任务
     * @param sequence 执行顺序
     * @return
     */
    public Boolean processConvertStatus(ConvertToAimStatus convertToAimStatus,Map<String, ActivityTotal> map,int sequence) {
        if(map==null){
            log.warn("processConvertStatus 被更新数据信息map为空！");
        }
        boolean update=false;
        Iterator<Map.Entry<String, ActivityTotal>> iterator = map.entrySet().iterator();
        while(iterator.hasNext()){
            ActivityTotal data = iterator.next().getValue();

            //这里判断需不需要扭转
            if(data.sequence()!=sequence ||
                    !data.needConvert(convertToAimStatus)){
                continue;
            }
            //这里进行扭转
            if(!data.convert(convertToAimStatus)){
                throw new ServiceException(ServiceErrorCodeConstants.CONVERT_STATUS_ERROR);
            }

            //走到这里表明扭转成功
            update=true;
            iterator.remove();
        }
        return update;

    }

}

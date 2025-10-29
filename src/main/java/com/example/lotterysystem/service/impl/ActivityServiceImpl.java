package com.example.lotterysystem.service.impl;

import com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants;
import com.example.lotterysystem.common.exception.ServiceException;
import com.example.lotterysystem.common.utils.ConvertUtil;
import com.example.lotterysystem.common.utils.JacksonUtil;
import com.example.lotterysystem.common.utils.RedisUtil;
import com.example.lotterysystem.controller.param.ActivityCreateParam;
import com.example.lotterysystem.controller.param.ActivityPrizeListParam;
import com.example.lotterysystem.controller.param.ActivityUserListParam;
import com.example.lotterysystem.controller.param.PageListParam;
import com.example.lotterysystem.dao.Mapper.ActivityMapper;
import com.example.lotterysystem.dao.Mapper.PrizeMapper;
import com.example.lotterysystem.dao.Mapper.UserMapper;
import com.example.lotterysystem.dao.dataobject.ActivityDO;
import com.example.lotterysystem.dao.dataobject.ActivityPrizeDO;
import com.example.lotterysystem.dao.dataobject.ActivityUserDO;
import com.example.lotterysystem.dao.dataobject.PrizeDO;
import com.example.lotterysystem.service.ActivityService;
import com.example.lotterysystem.service.dto.ActivityCreateDetailDTO;
import com.example.lotterysystem.service.dto.ActivityListDTO;
import com.example.lotterysystem.service.dto.PageListDTO;
import com.example.lotterysystem.service.enums.ActivityPrizeEnum;
import com.example.lotterysystem.service.enums.ActivityPrizeTiersEnum;
import com.example.lotterysystem.service.enums.ActivityStatusEnum;
import com.example.lotterysystem.service.enums.ActivityUserEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Transactional(rollbackFor = Exception.class)//日志回滚
@Service
public class ActivityServiceImpl implements ActivityService {
    @Autowired
    ActivityMapper activityMapper;
    @Autowired
    UserMapper userMapper;
    @Autowired
    PrizeMapper prizeMapper;
    @Autowired
    RedisUtil redisUtil;

    private final String ACTIVITY_PREFIX = "ACTIVITY_";
    private final Long TIME_OUT = 5 * 60 * 1000L;

    @Override
    public ActivityCreateDetailDTO activityCreate(ActivityCreateParam param) {
        if (param == null) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_INFO_IS_EMPTY);
        }
        //校验参数的合格性
        checkParam(param);
        //活动信息入库
        ActivityDO activityDO = new ActivityDO();
        activityDO.setActivityName(param.getActivityName());
        activityDO.setDescription(param.getDescription());
        activityDO.setStatus(ActivityStatusEnum.RUNNING);
        int result = activityMapper.insertActivity(activityDO);
        if (result != 1) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_INFO_ERROR);
        }
        //活动关联的奖项入库
        List<ActivityPrizeDO> activityPrizeDO = param.getPrizeList().stream()
                .map(prizeList -> {
                    ActivityPrizeDO prizeDO = new ActivityPrizeDO();
                    prizeDO.setActivityId(activityDO.getId());
                    prizeDO.setPrizeId(prizeList.getPrizeId());
                    prizeDO.setPrizeAmount(prizeList.getPrizeAmount());
                    prizeDO.setPrizeTiers(ActivityPrizeTiersEnum.forName(prizeList.getPrizeTiers()));
                    prizeDO.setStatus(ActivityPrizeEnum.INIT);
                    return prizeDO;
                }).collect(Collectors.toList());
        int prizeResult = activityMapper.batchInsertPrize(activityPrizeDO);
        if (prizeResult < 1) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_ERROR);
        }

        //活动关联的人员入库
        List<ActivityUserDO> activityUserDO = param.getUserList().stream()
                .map(userList -> {
                    ActivityUserDO userDO = new ActivityUserDO();
                    userDO.setActivityId(activityDO.getId());
                    userDO.setUserId(userList.getUserId());
                    userDO.setUserName(userList.getUserName());
                    userDO.setStatus(ActivityUserEnum.INIT);
                    return userDO;
                }).collect(Collectors.toList());
        int userResult = activityMapper.batchInsertUser(activityUserDO);
        if (userResult < 1) {
            throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_USER_ERROR);
        }
        //活动的整合
        //需要根据已有的 prizeId 当前奖项的信息
        List<Long> ids = activityPrizeDO.stream().map(ActivityPrizeDO::getPrizeId).toList();
        List<PrizeDO> prizeDO = activityMapper.selectPrizeByIds(ids);
        ActivityCreateDetailDTO detailDTO = ConvertUtil.convertToActivityCreateDetailDTO(activityDO, activityPrizeDO, activityUserDO, prizeDO);
        cacheActivity(detailDTO);
        return detailDTO;
    }

    /**
     * 获取活动列表
     *
     * @param param 参数
     * @return 返回列表信息
     */

    @Override
    public PageListDTO<ActivityListDTO> findActivityList(PageListParam param) {
        //查询出总的个数
        long total = activityMapper.selectActivityListCount();
        //查询出特定查询范围的活动列表
        List<ActivityDO> activityListDO = activityMapper.selectActivityList(param.offset(), param.getPageSize());
        PageListDTO<ActivityListDTO> pageListDTO = new PageListDTO<>();
        pageListDTO.setTotal(total);
        pageListDTO.setRecords(activityListDO.stream()
                .map(activityDO -> {
                    ActivityListDTO activityListDTO = new ActivityListDTO();
                    activityListDTO.setActivityId(activityDO.getId());
                    activityListDTO.setActivityName(activityDO.getActivityName());
                    activityListDTO.setDescription(activityDO.getDescription());
                    activityListDTO.setStatus(activityDO.getStatus());
                    return activityListDTO;
                }).collect(Collectors.toList()));
        return pageListDTO;
    }

    /**
     * 获取活动详情信息
     *
     * @param activityId 活动id
     * @return 返回创建的活动信息
     */
    @Override
    public ActivityCreateDetailDTO findActivityDetailInfo(Long activityId) {
        //从 redis 中获取到了数据
        String infos = redisUtil.get(ACTIVITY_PREFIX + activityId);
        if (null != infos) {
            return JacksonUtil.readeValue(infos, ActivityCreateDetailDTO.class);
        }
        //走到这里说明redis中没有存储我们想要的数据，可能是因为没有存储进去，还有可能就是因为 redis 中的数据已经过期了，此时需要重新将数据放回 redis 中
        //查询活动表
        ActivityDO aDO = activityMapper.selectActivityById(activityId);
        //查询活动关联的人员表
        List<ActivityUserDO> uDO = activityMapper.selectActivityUsersById(activityId);
        //查询活动关联的奖品表---这里查询到了与活动关联的奖品的信息
        List<ActivityPrizeDO> apDO = activityMapper.selectActivityPrizeById(activityId);
        //查询奖品表
        List<Long> ids = apDO.stream().map(ActivityPrizeDO::getPrizeId).toList();
        List<PrizeDO> pDO = activityMapper.selectPrizeByIds(ids);
        //将新获取的数据进行一个整合
        ActivityCreateDetailDTO detailDTO = ConvertUtil.convertToActivityCreateDetailDTO(aDO, apDO, uDO, pDO);
        cacheActivity(detailDTO);//将数据存放进 redis
        return detailDTO;
    }

    /**
     * 实时更新活动详细信息（可能会有状态的扭转什么的）
     *
     * @param activityId 活动id
     */
    @Override
    public void updateActivityInfoCache(Long activityId) {
        //更新缓存
        if (activityId == null) {
            log.warn("要更新缓存数据的活动id为空！");
        }
        try {
            ActivityDO aDO = activityMapper.selectActivityById(activityId);
            //查询活动关联的人员表
            List<ActivityUserDO> uDO = activityMapper.selectActivityUsersById(activityId);
            //查询活动关联的奖品表---这里查询到了与活动关联的奖品的信息
            List<ActivityPrizeDO> apDO = activityMapper.selectActivityPrizeById(activityId);
            //查询奖品表
            List<Long> ids = apDO.stream().map(ActivityPrizeDO::getPrizeId).toList();
            List<PrizeDO> pDO = activityMapper.selectPrizeByIds(ids);
            //将新获取的数据进行一个整合
            ActivityCreateDetailDTO detailDTO = ConvertUtil.convertToActivityCreateDetailDTO(aDO, apDO, uDO, pDO);
            cacheActivity(detailDTO);//将数据存放进 redis
        } catch (Exception e) {
            log.warn("缓存数据更新失败！");
        }
    }

    /**
     * 这里存入了创建活动时的详细信息
     *
     * @param detailDTO 活动详细信息
     */
    //存入 redis
    private void cacheActivity(ActivityCreateDetailDTO detailDTO) {
        if (detailDTO == null || detailDTO.getActivityId() == null) {
            log.warn("Redis缓存失败,cacheActivity:活动不存在");
            return;
        }
        //KEY 为前缀＋活动id
        //value 为Jason格式的 detail
        String key = ACTIVITY_PREFIX + detailDTO.getActivityId();
        String value = JacksonUtil.writeValueAsString(detailDTO);
        try {
            redisUtil.set(key, value, TIME_OUT);
        } catch (Exception e) {
            log.warn("Redis缓存失败,cacheActivity:{}", e.getMessage(), e);
        }
    }

    /**
     * 从 redis 中获取活动详情信息
     *
     * @param key
     * @return
     */
    private ActivityCreateDetailDTO getActivity(String key) {
        if (key == null) return null;
        try {
            String detail = redisUtil.get(key);
            return JacksonUtil.readeValue(detail, ActivityCreateDetailDTO.class);
        } catch (Exception e) {
            log.warn("从Redis中取数据失败,getActivity:{}", e.getMessage(), e);
            return null;
        }
    }

    private void checkParam(ActivityCreateParam param) {
        //校验用户信息
        List<ActivityUserListParam> userList = param.getUserList();
        List<Long> userIdList = userList.stream()
                .map(ActivityUserListParam::getUserId)
                .distinct()//去掉重复Id
                .toList();
        List<Long> userIdDO = userMapper.findUserListById(userIdList);
        for (long id : userIdList) {
            if (!userIdDO.contains(id)) {
                throw new ServiceException(ServiceErrorCodeConstants.USER_INFO_ERROR);
            }
        }
        //校验奖品信息
        List<ActivityPrizeListParam> prizeList = param.getPrizeList();
        List<Long> prizeIDList = prizeList.stream()
                .map(ActivityPrizeListParam::getPrizeId)
                .distinct()
                .toList();
        List<Long> prizeIdDO = prizeMapper.findPrizeById(prizeIDList);
        for (Long id : prizeIDList) {
            if (!prizeIdDO.contains(id)) {
                throw new ServiceException(ServiceErrorCodeConstants.PRIZE_INFO_ERROR);
            }
        }
        //校验用户和奖品的数量信息
        long countByUser = userList.size();
        long countByPrize = param.getPrizeList()
                .stream()
                .mapToLong(ActivityPrizeListParam::getPrizeAmount)//这里好像必须要转化为long类型之后才会可以使用sum()
                .sum();
        if (countByPrize > countByUser) {
            throw new ServiceException(ServiceErrorCodeConstants.PRIZE_USER_ERROR);
        }
        // 校验活动奖品等奖有效性
        param.getPrizeList().forEach(prize -> {
            if (null == ActivityPrizeTiersEnum.forName(prize.getPrizeTiers())) {
                throw new ServiceException(ServiceErrorCodeConstants.ACTIVITY_PRIZE_TIERS_ERROR);
            }
        });

    }
}

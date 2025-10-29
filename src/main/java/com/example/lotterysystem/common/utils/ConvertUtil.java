package com.example.lotterysystem.common.utils;

import cn.hutool.crypto.digest.DigestUtil;
import com.example.lotterysystem.common.errorcode.ControllerErrorCodeConstants;
import com.example.lotterysystem.common.exception.ControllerException;
import com.example.lotterysystem.controller.param.PrizeCreateParam;
import com.example.lotterysystem.controller.param.UserRegisterParam;
import com.example.lotterysystem.controller.result.*;
import com.example.lotterysystem.dao.dataobject.*;
import com.example.lotterysystem.service.dto.*;
import com.example.lotterysystem.service.enums.UserIdentityEnum;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class ConvertUtil {
    public static UserRegisterResult convertToUserRegisterResult(UserRegisterDTO userRegisterDTO) {
        UserRegisterResult result = new UserRegisterResult();
        if (null == userRegisterDTO) {
            throw new ControllerException(ControllerErrorCodeConstants.REGISTER_ERROR);
        }
        result.setUserId(userRegisterDTO.getUserId());
        return result;
    }

    public static UserDO convertToUserDO(UserRegisterParam param) {
        UserDO userDo = new UserDO();
        userDo.setEmail(param.getEmail());
        userDo.setIdentity(UserIdentityEnum.forName(param.getIdentity()));
        userDo.setPhoneNumber(new Encrypt(param.getPhoneNumber()));
        userDo.setUserName(param.getName());
        if (StringUtils.hasText(param.getPassword()))
            userDo.setPassword(DigestUtil.sha256Hex(param.getPassword()));//对密码进行加密
        return userDo;
    }

    public static UserLoginResult convertToUserLoginResult(UserLoginDTO userLoginDTO) {
        UserLoginResult userLoginResult = new UserLoginResult();
        userLoginResult.setIdentity(userLoginDTO.getIdentity().name());
        userLoginResult.setToken(userLoginDTO.getToken());
        return userLoginResult;
    }

    public static UserLoginDTO convertToUserDTO(String token, String identity) {
        UserLoginDTO userLoginDTO = new UserLoginDTO();
        userLoginDTO.setIdentity(UserIdentityEnum.forName(identity));
        userLoginDTO.setToken(token);
        return userLoginDTO;
    }

    public static List<UserListResult> convertToListUserListResult(List<UserListDTO> users) {
        if (CollectionUtils.isEmpty(users)) {
            return Arrays.asList();  //当数据库中没有人员信息的时候返回的就是null
        }
        List<UserListResult> userListResult = users.stream().map(userListDTO -> {
            UserListResult user = new UserListResult();
            user.setUserId(userListDTO.getUserId());
            user.setUserName(userListDTO.getUserName());
            user.setIdentity(userListDTO.getIdentity().name());
            return user;
        }).collect(Collectors.toList());  //当数据库中没有人员信息的时候返回的就是null
        return userListResult;
    }

    public static List<UserListDTO> convertToUserListDTO(List<UserDO> users) {
        if (CollectionUtils.isEmpty(users)) {
            return Arrays.asList();
        }
        List<UserListDTO> listDTOS = users.stream().map(userDO -> {
            UserListDTO userListDTO = new UserListDTO();
            userListDTO.setUserId(userDO.getId());
            userListDTO.setUserName(userDO.getUserName());
            userListDTO.setIdentity(userDO.getIdentity());
            userListDTO.setEmail(userDO.getEmail());
            userListDTO.setPhoneNumber(userDO.getPhoneNumber().getValue());
            return userListDTO;
        }).collect(Collectors.toList());
        return listDTOS;
    }

    public static PrizeCreateResult convertToPrizeCreateResult(PrizeCreateDTO prizeCreateDTO) {
        PrizeCreateResult prizeCreateResult = new PrizeCreateResult();
        prizeCreateResult.setPrizeId(prizeCreateDTO.getPrizeId());
        return prizeCreateResult;
    }

    public static PrizeDO convertToPrizeDO(PrizeCreateParam param, String path) {
        PrizeDO prizeDO = new PrizeDO();
        prizeDO.setPrice(param.getPrice());
        prizeDO.setDescription(param.getDescription());
        prizeDO.setImageUrl(path);
        prizeDO.setName(param.getPrizeName());
        return prizeDO;
    }

    public static PageListDTO<PrizeDO> convertToPrizeListDTO(List<PrizeDO> prizeDO, long total) {
        PageListDTO<PrizeDO> pageListDTOS = new PageListDTO<>();
        pageListDTOS.setRecords(prizeDO);
        pageListDTOS.setTotal(total);
        return pageListDTOS;
    }

    public static PrizeListResult convertToPrizeListResult(PageListDTO<PrizeListDTO> pageListDTO) {
        PrizeListResult prizeListResult = new PrizeListResult();
        prizeListResult.setTotal(pageListDTO.getTotal());
        prizeListResult.setRecords(pageListDTO.getRecords()
                .stream()
                .map(prize -> {
                    PrizeListResult.PrizeInfo prizeInfo = new PrizeListResult.PrizeInfo();
                    prizeInfo.setPrizeId(prize.getPrizeId());
                    prizeInfo.setDescription(prize.getDescription());
                    prizeInfo.setImageUrl(prize.getImageUrl());
                    prizeInfo.setPrice(prize.getPrice());
                    prizeInfo.setName(prize.getName());
                    return prizeInfo;
                }).collect(Collectors.toList()));
        return prizeListResult;
    }

    public static ActivityCreateResult convertToActivityCreateResult(ActivityCreateDetailDTO activityCreateDetailDTO) {
        ActivityCreateResult activityCreateResult = new ActivityCreateResult();
        activityCreateResult.setActivityId(activityCreateDetailDTO.getActivityId());
        return activityCreateResult;
    }

    /**
     * 将活动相关联的信息整合到一起
     *
     * @param activityDO
     * @param activityPrizeDO
     * @param activityUserDO
     * @param prizeDO
     * @return
     */

    public static ActivityCreateDetailDTO convertToActivityCreateDetailDTO(ActivityDO activityDO,
                                                                           List<ActivityPrizeDO> activityPrizeDO,
                                                                           List<ActivityUserDO> activityUserDO,
                                                                           List<PrizeDO> prizeDO) {
        ActivityCreateDetailDTO detailDTO = new ActivityCreateDetailDTO();

        //补全活动信息
        detailDTO.setActivityName(activityDO.getActivityName());
        detailDTO.setActivityId(activityDO.getId());
        detailDTO.setDescription(activityDO.getDescription());
        detailDTO.setStatus(activityDO.getStatus());
        //补全奖品信息
        List<ActivityCreateDetailDTO.ActivityPrizeDTO> prizeList = activityPrizeDO.stream().map(apDTO -> {
            ActivityCreateDetailDTO.ActivityPrizeDTO dto = new ActivityCreateDetailDTO.ActivityPrizeDTO();
            dto.setPrizeAmount(apDTO.getPrizeAmount());
            dto.setPrizeTiers(apDTO.getPrizeTiers());
            dto.setPrizeId(apDTO.getPrizeId());
            dto.setStatus(apDTO.getStatus());
            Optional<PrizeDO> optionalPrizeDO = prizeDO.stream().filter(pDO -> pDO.getId().equals(apDTO.getPrizeId()))
                    .findFirst();
            optionalPrizeDO.ifPresent(pDO -> {
                dto.setName(pDO.getName());
                dto.setPrice(pDO.getPrice());
                dto.setImageUrl(pDO.getImageUrl());
                dto.setDescription(pDO.getDescription());
            });
            return dto;
        }).collect(Collectors.toList());
        detailDTO.setActivityPrizeDTOList(prizeList);
        //补全人员信息
        List<ActivityCreateDetailDTO.ActivityUserDTO> userPrize =
                activityUserDO.stream().map(user -> {
                    ActivityCreateDetailDTO.ActivityUserDTO dto = new ActivityCreateDetailDTO.ActivityUserDTO();
                    dto.setUserId(user.getUserId());
                    dto.setUserName(user.getUserName());
                    dto.setStatus(user.getStatus());
                    return dto;
                }).collect(Collectors.toList());
        detailDTO.setActivityUserDTOList(userPrize);
        return detailDTO;
    }

    /**
     * @param activityListDTO 是一个泛型类型为 ActivityDO 的 List
     * @return 活动列表信息统一返回
     */

    public static ActivityListResult convertToActivityListResult(PageListDTO<ActivityListDTO> activityListDTO) {
        ActivityListResult activityListResult = new ActivityListResult();
        activityListResult.setTotal(activityListDTO.getTotal());
        activityListResult.setRecords(activityListDTO.getRecords()
                .stream()
                .map(activityDTO -> {
                    ActivityListResult.ActivityInfo activityInfo = new ActivityListResult.ActivityInfo();
                    activityInfo.setActivityId(activityDTO.getActivityId());
                    activityInfo.setActivityName(activityDTO.getActivityName());
                    activityInfo.setDescription(activityDTO.getDescription());
                    activityInfo.setValid(activityDTO.valid());
                    return activityInfo;
                }).collect(Collectors.toList()));
        return activityListResult;
    }

    public static ActivityDetailResult convertToActivityDetailResult(ActivityCreateDetailDTO detailDTO) {
        ActivityDetailResult activityDetailResult = new ActivityDetailResult();
        activityDetailResult.setActivityId(detailDTO.getActivityId());
        activityDetailResult.setActivityName(detailDTO.getActivityName());
        activityDetailResult.setDescription(detailDTO.getDescription());
        activityDetailResult.setValid(detailDTO.valid());
        activityDetailResult.setPrizes(detailDTO.getActivityPrizeDTOList()
                .stream()
                .sorted(Comparator.comparingInt(detailPrizeInfo -> detailPrizeInfo.getPrizeTiers().getCode()))//将流中的数据先根据等级进行一个排序
                .map(detailPrizeInfo -> {
                    ActivityDetailResult.PrizeDTO prizeDTO = new ActivityDetailResult.PrizeDTO();
                    prizeDTO.setDescription(detailPrizeInfo.getDescription());
                    prizeDTO.setImageUrl(detailPrizeInfo.getImageUrl());
                    prizeDTO.setPrice(detailPrizeInfo.getPrice());
                    prizeDTO.setName(detailPrizeInfo.getName());
                    prizeDTO.setPrizeId(detailPrizeInfo.getPrizeId());
                    prizeDTO.setPrizeAmount(detailPrizeInfo.getPrizeAmount());
                    prizeDTO.setPrizeTierName(detailPrizeInfo.getPrizeTiers().getRank());
                    prizeDTO.setValid(detailPrizeInfo.valid());
                    return prizeDTO;
                }).collect(Collectors.toList()));
        activityDetailResult.setUsers(detailDTO.getActivityUserDTOList()
                .stream()
                .map(detailUserInfo -> {
                    ActivityDetailResult.UserDTO userDTO = new ActivityDetailResult.UserDTO();
                    userDTO.setUserId(detailUserInfo.getUserId());
                    userDTO.setUserName(detailUserInfo.getUserName());
                    userDTO.setValid(detailUserInfo.valid());
                    return userDTO;
                }).collect(Collectors.toList()));
        return activityDetailResult;
    }

    public static List<WinningRecordsResult> convertToWinningRecordsResult(List<WinningRecordsDTO> winningRecordsDTOS) {
        return winningRecordsDTOS.stream()
                .map(winningRecordsDTO -> {
                    WinningRecordsResult winningRecordsResult = new WinningRecordsResult();
                    winningRecordsResult.setWinnerId(winningRecordsDTO.getWinnerId());
                    winningRecordsResult.setWinnerName(winningRecordsDTO.getWinnerName());
                    winningRecordsResult.setPrizeName(winningRecordsDTO.getPrizeName());
                    winningRecordsResult.setPrizeTier(winningRecordsDTO.getPrizeTier().getRank());
                    winningRecordsResult.setWinningTime(winningRecordsDTO.getWinningTime());
                    return winningRecordsResult;
                }).collect(Collectors.toList());
    }

    public static List<WinningRecordsDTO> convertToWinningRecordsDTO(List<WinningMessageDO> winningMessage) {
        return winningMessage.stream().map(winningMessageDO -> {
            WinningRecordsDTO winningRecordsDTO = new WinningRecordsDTO();
            winningRecordsDTO.setWinnerId(winningMessageDO.getWinnerId());
            winningRecordsDTO.setWinnerName(winningMessageDO.getWinnerName());
            winningRecordsDTO.setPrizeName(winningMessageDO.getPrizeName());
            winningRecordsDTO.setPrizeTier(winningMessageDO.getPrizeTier());
            winningRecordsDTO.setWinningTime(winningMessageDO.getWinningTime());
            return winningRecordsDTO;
        }).collect(Collectors.toList());
    }
}

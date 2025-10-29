package com.example.lotterysystem.common.errorcode;

public interface ServiceErrorCodeConstants {
    //------ 人员模块错误码 ------
    ErrorCode REGISTER_INFO_EMPTY = new ErrorCode(100, "注册用户信息为空");
    ErrorCode EMAIL_ERROR = new ErrorCode(101, "邮箱错误");
    ErrorCode PHONE_NUMBER_ERROR = new ErrorCode(102, "手机号错误");
    ErrorCode IDENTITY_ERROR = new ErrorCode(103, "身份错误");
    ErrorCode PASSWORD_IS_EMPTY = new ErrorCode(104, "密码为空");
    ErrorCode PASSWORD_ERROR = new ErrorCode(105, "密码错误");
    ErrorCode EMAIL_NOT_UNIQUE = new ErrorCode(106, "邮箱信息不唯一");
    ErrorCode EMAIL_IS_EMPTY = new ErrorCode(107, "邮箱为空");
    ErrorCode PHONE_NUMBER_NOT_UNIQUE = new ErrorCode(108, "电话信息不唯一");
    ErrorCode PHONE_NUMBER_IS_EMPTY = new ErrorCode(109, "邮箱为空");
    ErrorCode LOGIN_INFO_IS_EMPTY = new ErrorCode(110, "登录信息为空");
    ErrorCode LOGIN_INFO_ERROR = new ErrorCode(111, "登录信息错误");
    ErrorCode USER_INFO_IS_EMPTY = new ErrorCode(112, "用户信息为空");
    ErrorCode VERIFICATION_ERROR = new ErrorCode(113, "验证码校验失败");
    //------ 登录校验错误码 -------
    ErrorCode TOKEN_INFO_ERROR = new ErrorCode(200, "token不存在");
    //------ 图片模块错误码 -------
    ErrorCode UPLOAD_PIC_ERROR = new ErrorCode(300, "图片上传失败");
    //------ 奖品模块错误码 ------
    ErrorCode PRIZE_UPLOAD_ERROR = new ErrorCode(400, "奖品上传失败");
    //------ 活动模块错误码 ------
    ErrorCode USER_INFO_ERROR = new ErrorCode(500, "用户数据异常");
    ErrorCode PRIZE_INFO_ERROR = new ErrorCode(501, "奖项数据异常");
    ErrorCode PRIZE_USER_ERROR = new ErrorCode(502, "用户和奖项数据匹配异常");
    ErrorCode ACTIVITY_INFO_ERROR = new ErrorCode(503, "活动信息创建失败");
    ErrorCode ACTIVITY_PRIZE_ERROR = new ErrorCode(504, "奖品信息创建失败");
    ErrorCode ACTIVITY_USER_ERROR = new ErrorCode(504, "用户信息创建失败");
    ErrorCode ACTIVITY_INFO_IS_EMPTY = new ErrorCode(505, "活动消息为空");
    ErrorCode ACTIVITY_PRIZE_TIERS_ERROR = new ErrorCode(506, "活动奖品等级设计错误");
    //------ 抽奖错误码 -------
    ErrorCode ACTIVITY_OR_PRIZE_IS_EMPTY = new ErrorCode(600, "活动不存在");
    ErrorCode ACTIVITY_IS_NOT_VALID = new ErrorCode(601, "活动无效");
    ErrorCode ACTIVITY_PRIZE_IS_NOT_VALID = new ErrorCode(602, "活动奖品无效");
    ErrorCode ACTIVITY_PRIZE_USER_NOT_EQUALS = new ErrorCode(603, "活动奖品数量与人员数量不等");
    ErrorCode CONVERT_STATUS_ERROR = new ErrorCode(604, "状态扭转失败");
    ErrorCode WINNER_MESSAGE_FALL_DATABASE_ERROR = new ErrorCode(605, "获奖信息落库失败");
}


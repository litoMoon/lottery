package com.example.lotterysystem.common.errorcode;

public interface GlobalErrorCodeConstants {
    ErrorCode INTERNAL_SERVER_ERROR = new ErrorCode(500, "系统异常");
    ErrorCode SUCCESS = new ErrorCode(200, "成功");
    ErrorCode UNKNOWN = new ErrorCode(999, "未知错误");

}

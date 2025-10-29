package com.example.lotterysystem.common.exception;

import com.example.lotterysystem.common.errorcode.ErrorCode;
import lombok.Data;
import lombok.EqualsAndHashCode;

//data会生成自己的equals和hashcode方法，就无法用父类的
//不写 @EqualsAndHashCode(callSuper = true)可能会出现问题
@Data
@EqualsAndHashCode(callSuper = true)
public class ServiceException extends RuntimeException {
    /**
     * @see com.example.lotterysystem.common.errorcode.ServiceErrorCodeConstants
     */
    private Integer code;
    private String msg;

    //写不带参数的构造是为了序列化
    public ServiceException() {
    }

    public ServiceException(Integer code, String msg) {
//        super(msg);
        this.code = code;
        this.msg = msg;
    }

    public ServiceException(ErrorCode errorCode) {
//        super(errorCode.getMassage());
        this.code = errorCode.getCode();
        this.msg = errorCode.getMassage();
    }
}

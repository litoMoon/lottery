package com.example.lotterysystem.common.errorcode;

import lombok.Data;

@Data
public class ErrorCode {

    private Integer code;
    private String massage;

    public ErrorCode(Integer code, String msg) {
        this.code = code;
        this.massage = msg;

    }
}

package com.example.lotterysystem.controller.result;

import com.example.lotterysystem.service.dto.UserListDTO;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class UserListResult implements Serializable {
    private Long userId;
    private String userName;
    private String identity;

}

package com.example.lotterysystem.service.dto;

import com.example.lotterysystem.dao.dataobject.Encrypt;
import com.example.lotterysystem.service.enums.UserIdentityEnum;
import lombok.Data;

@Data
public class UserListDTO {
    private Long userId;
    private String userName;
    private String email;
    private UserIdentityEnum identity;
    private String phoneNumber;
}

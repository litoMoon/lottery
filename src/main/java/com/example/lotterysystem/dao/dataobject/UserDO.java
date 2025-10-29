package com.example.lotterysystem.dao.dataobject;

import com.example.lotterysystem.service.enums.UserIdentityEnum;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UserDO extends BaseDO {
    private String userName;
    private String email;
    private UserIdentityEnum identity;
    private String password;
    private Encrypt phoneNumber;

}

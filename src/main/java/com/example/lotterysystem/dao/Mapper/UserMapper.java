package com.example.lotterysystem.dao.Mapper;

import com.example.lotterysystem.dao.dataobject.Encrypt;
import com.example.lotterysystem.dao.dataobject.UserDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {
    @Select("select count(*) from user where email=#{email}")
    int countByEmail(@Param("email") String email);

    @Select("select count(*) from user where phone_number=#{phone_number}")
    int countByPhoneNumber(@Param("phone_number") Encrypt encrypt);//前面的注解中的字符串是给后面参数的重命名

    /**
     * 当传递的参数是对象时，填写到 sql 语句中的参数（#{}），会自动与对象中已有的一一对应
     *
     * @param userDo
     */
    @Insert("insert into user(email,identity,password,phone_number,user_name)" +
            " values(#{email},#{identity},#{password},#{phoneNumber},#{userName})")

    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    void insert(UserDO userDo);

    /**
     * 根据电话号码查询相应的数据库信息
     *
     * @param encrypt
     * @return
     */
    @Select("select * from user where phone_number=#{phoneNumber}")
    UserDO selectByMobile(@Param("phoneNumber") Encrypt encrypt);

    /**
     * 根据邮箱信息查询相应的数据库信息
     *
     * @param loginName
     * @return
     */
    @Select("select * from user where email=#{email}")
    UserDO selectByMail(@Param("email") String loginName);

    /**
     * 这是一个脚本动态sql
     *
     * @param identity
     * @return
     */
    @Select("<script> " +
            "select * from user " +
            "<if test=\"identity!=null\" > " +
            "where identity =#{identity } " +
            "</if>" +
            "order by id desc " +
            "</script>")
    List<UserDO> selectUserListByIdentity(String identity);

    //需要动态查询
    @Select("<script> " +
            " select id from user" +
            " where id in" +
            " <foreach collection='userIdList' item='id' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<Long> findUserListById(@Param("userIdList") List<Long> userIdList);

    @Select("<script> " +
            " select * from user" +
            " where id in" +
            " <foreach collection='userIdList' item='id' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<UserDO> selectUserInfoByUserIds(@Param("userIdList") List<Long> ids);
}

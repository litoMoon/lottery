package com.example.lotterysystem.dao.Mapper;

import com.example.lotterysystem.dao.dataobject.PrizeDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PrizeMapper {

    @Insert("insert into prize(description,image_url,name,price) " +
            "values(#{description},#{imageUrl},#{name},#{price}) ")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insert(PrizeDO prizeDO);

    @Select("select * from prize order by id desc limit #{offset},#{pageSize}")
    List<PrizeDO> selectPrizeList(int offset, long pageSize);

    @Select("select count(1) from prize ")
    Long selectPrizeListCount();

    @Select("<script>" +
            " select id from prize" +
            " where id in" +
            " <foreach collection='prizeIDList' item='id' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<Long> findPrizeById(@Param("prizeIDList") List<Long> prizeIDList);

    @Select("select * from prize where id=#{prizeId}")
    PrizeDO findSinglePrizeById(@Param("prizeId") Long prizeId);

    @Select("select * from prize where id=#{prizeId}")
    PrizeDO selectPrizeInfoByPrizeId(@Param("prizeId") Long prizeId);
}

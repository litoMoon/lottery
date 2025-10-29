package com.example.lotterysystem.dao.Mapper;

import com.example.lotterysystem.dao.dataobject.*;
import com.example.lotterysystem.service.enums.ActivityUserEnum;
import lombok.Data;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityMapper {

    @Insert("insert into activity (activity_name,description,status) " +
            "values(#{activityDO.activityName},#{activityDO.description},#{activityDO.status})")
    @Options(useGeneratedKeys = true, keyProperty = "id", keyColumn = "id")
    int insertActivity(@Param("activityDO") ActivityDO activityDO);

    @Insert("<script>" +
            " insert into activity_prize" +
            " (activity_id,prize_amount,prize_id,prize_tiers,status)" +
            " values" +
            " <foreach collection='activityPrizeDO' item='item' separator=','>" +
            " (#{item.activityId},#{item.prizeAmount},#{item.prizeId},#{item.prizeTiers},#{item.status})" +
            " </foreach>" +
            " </script>")
    int batchInsertPrize(@Param("activityPrizeDO") List<ActivityPrizeDO> activityPrizeDO);

    @Insert("<script>" +
            " insert into activity_user " +
            " (activity_id,user_id,user_name,status)" +
            " values" +
            " <foreach collection='activityUserDO' item='item' separator=','>" +
            " (#{item.activityId},#{item.userId},#{item.userName},#{item.status})" +
            " </foreach>" +
            " </script>")
    int batchInsertUser(@Param("activityUserDO") List<ActivityUserDO> activityUserDO);

    @Select("<script>" +
            " select * from prize" +
            " where id in" +
            " <foreach collection='ids' item='item' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            " </script>")
    List<PrizeDO> selectPrizeByIds(List<Long> ids);

    @Select("select * from activity order by id desc limit #{offset},#{pageSize}")
    List<ActivityDO> selectActivityList(int offset, long pageSize);//查询出的数据放入DO中

    @Select("select count(1) from activity ")
    Long selectActivityListCount();

    @Select("select * from activity where id=#{activityId}")
    ActivityDO selectActivityById(@Param("activityId") Long activityId);

    @Select("<script>" +
            " select * from activity_user where activity_id=#{activityId} and user_id in" +
            " <foreach collection='ids' item='id' open='(' separator=',' close=')'>" +
            " #{id}" +
            " </foreach>" +
            " </script>")
    List<ActivityUserDO> batchSelectActivityUsersById(@Param("activityId") Long activityId, @Param("ids") List<Long> ids);

    @Select("select * from activity_user where activity_id=#{activityId}")
    List<ActivityUserDO> selectActivityUsersById(@Param("activityId") Long activityId);

    @Select("select * from activity_prize where activity_id=#{activityId}")
    List<ActivityPrizeDO> selectActivityPrizeById(@Param("activityId") Long activityId);

    @Select("select * from activity_prize where activity_id=#{activityId} and prize_id=#{prizeId}")
    ActivityPrizeDO selectExistByPrizeIdAndActivityId(Long prizeId, Long activityId);

    @Update("update activity set status=#{status} where id=#{activityId}")
    void upDateInfoById(@Param("activityId") Long activityId, @Param("status") String targetStatus);

    @Select("select * from activity_prize where prize_id=#{prizeId} and activity_id=#{activityId}")
    ActivityPrizeDO batchSelectActivityPrizeInfo(@Param("activityId") Long activity, @Param("prizeId") Long prizeId);

    @Select("select * from activity_prize where prize_id=#{prizeId} ")
    ActivityPrizeDO selectActivityPrizeInfo(@Param("prizeId") Long prizeId);

    @Update("update activity_prize set status=#{status} where activity_id=#{activityId} and prize_id=#{prizeId}")
    void udDatePrizeInfo(@Param("activityId") Long activityId, @Param("prizeId") Long prizeId, @Param("status") String targetStatus);

    @Update("<script>" +
            " update activity_user set status=#{status}" +
            " where activity_id=#{activityId} and user_id in" +
            " <foreach collection='ids' item='item' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            "</script>")
    void udDateUserInfo(@Param("activityId") Long activityId, List<Long> ids, @Param("status") String targetStatus);
//
//    @Insert("insert into winning_record(activity_id,activity_name," +
//            " prize_id,prize_name,prizr_tier," +
//            " winner_email,winner_id,winner_name,winner_phone_number,winning_time" +
//            " values(message.acticityId,message.activityName," +
//            " message.prizeId,message.prizeName,message.prizeTier," +
//            " message.winnerEmail,message.winnerId,message.winnerName,message.winnerPhoneNumber,message.winningTime))")

    @Insert("insert into winning_record (activity_id,activity_name," +
            "prize_id,prize_name,prize_tier," +
            "winner_email,winner_id,winner_name,winner_phone_number,winning_time)" +
            " values(#{activityId},#{activityName}," +
            "#{prizeId},#{prizeName},#{prizeTier}," +
            "#{winnerEmail},#{winnerId},#{winnerName},#{winnerPhoneNumber},#{winningTime})")
    int batchInsertWinnerMessage(WinningMessageDO winningMessageDO);

    @Select("select * from winning_record where activity_id=#{activityId}")
    List<WinningMessageDO> selectTotalWinnerMessage(@Param("activityId") Long activityId);

    @Select("<script>" +
            " select * from winning_record" +
            " where activity_id=#{activityId} and winner_id in" +
            " <foreach collection='winnerIds' item='item' open='(' separator=',' close=')'>" +
            " #{item}" +
            " </foreach>" +
            " </script>")
    List<WinningMessageDO> selectWinnersInfo(@Param("activityId") Long activityId, List<Long> winnerIds);

    @Select("select count(1) from winning_record where activity_id=#{activityId} and prize_id=#{prizeId}")
    int selectWinnerMessageCount(@Param("activityId") Long activityId, @Param("prizeId") Long prizeId);

    @Delete("<script>" +
            " delete from winning_record" +
            " where activity_id=#{activityId}" +
            " <if test=\"prizeId !=null\">" +
            " and prize_id=#{prizeId}" +
            " </if>" +
            " </script>")
    void deleteWinnerMessageInfo(@Param("activityId") Long activityId, @Param("prizeId") Long prizeId);

    @Select("<script>" +
            " select * from winning_record" +
            " where activity_id=#{activityId}" +
            " <if test=\"prizeId !=null\">" +
            " and prize_id=#{prizeId}" +
            " </if>" +
            " </script>")
    List<WinningMessageDO> selectWinningRecords(@Param("activityId") Long activityId, @Param("prizeId") Long prized);
}

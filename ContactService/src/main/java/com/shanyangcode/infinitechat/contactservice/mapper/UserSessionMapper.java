package com.shanyangcode.infinitechat.contactservice.mapper;

import com.shanyangcode.infinitechat.contactservice.model.UserSession;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author 雒勇涛
* @description 针对表【user_session】的数据库操作Mapper
* @createDate 2025-09-10 09:47:45
* @Entity com.shanyangcode.infinitechat.contactservice.model.UserSession
*/
@Mapper
public interface UserSessionMapper extends BaseMapper<UserSession> {
    @Select("SELECT us.session_id\n" +
            "FROM user_session us\n" +
            "INNER JOIN session s ON us.session_id = s.id\n" +
            "WHERE us.user_id IN (#{userId1}, #{userId2})\n" +
            "  AND us.status = 1\n" +
            "  AND s.type = 1\n" +
            "  AND s.status = 1\n" +
            "GROUP BY us.session_id\n" +
            "HAVING COUNT(DISTINCT us.user_id) = 2;\n")
    Long findCommonSingleChatSessionId(@Param("userId1") Long userId1, @Param("userId2") Long userId2);


}





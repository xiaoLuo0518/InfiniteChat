package com.shanyangcode.infinitechat.contactservice.mapper;

import com.shanyangcode.infinitechat.contactservice.model.Session;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author 雒勇涛
* @description 针对表【session(会话表)】的数据库操作Mapper
* @createDate 2025-09-12 10:29:52
* @Entity com.shanyangcode.infinitechat.contactservice.model.Session
*/
@Mapper
public interface SessionMapper extends BaseMapper<Session> {
    @Select("select s.id " +
            "from session s " +
            "join user_session us1 on s.id = us1.session_id and us1.user_id = #{userId} " +
            "join user_session us2 on s.id = us2.session_id and us2.user_id = #{receiverId} " +
            "where s.type = 1 and s.status !=2"
    )
    List<Session> findCommonSingleChatSessions(@Param("userId") Long userId, @Param("receiverId")Long receiverId);
}





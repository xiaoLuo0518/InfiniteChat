package com.shanyangcode.infinitechat.contactservice.mapper;

import com.shanyangcode.infinitechat.contactservice.model.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
* @author 雒勇涛
* @description 针对表【user(用户表)】的数据库操作Mapper
* @createDate 2025-09-09 20:38:18
* @Entity com.shanyangcode.infinitechat.contactservice.model.User
*/
@Mapper
public interface UserMapper extends BaseMapper<User> {

}





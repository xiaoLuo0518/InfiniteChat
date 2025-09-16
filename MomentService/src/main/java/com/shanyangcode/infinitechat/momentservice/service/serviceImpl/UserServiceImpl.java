package com.shanyangcode.infinitechat.momentservice.service.serviceImpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.momentservice.model.User;
import com.shanyangcode.infinitechat.momentservice.service.UserService;
import com.shanyangcode.infinitechat.momentservice.mapper.UserMapper;
import org.springframework.stereotype.Service;

/**
* @author 雒勇涛
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2025-09-01 17:51:42
*/
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

}





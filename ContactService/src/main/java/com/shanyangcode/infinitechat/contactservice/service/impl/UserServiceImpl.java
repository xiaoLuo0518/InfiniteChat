package com.shanyangcode.infinitechat.contactservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.shanyangcode.infinitechat.contactservice.mapper.UserMapper;

import com.shanyangcode.infinitechat.contactservice.model.User;
import com.shanyangcode.infinitechat.contactservice.service.UserService;
import org.springframework.stereotype.Service;

/**
 * @ClassName UserService
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/15 16:37
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

}

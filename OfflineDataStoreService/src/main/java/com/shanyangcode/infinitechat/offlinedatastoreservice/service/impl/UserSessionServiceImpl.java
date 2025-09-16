package com.shanyangcode.infinitechat.offlinedatastoreservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import com.shanyangcode.infinitechat.offlinedatastoreservice.mapper.UserSessionMapper;
import com.shanyangcode.infinitechat.offlinedatastoreservice.model.UserSession;
import com.shanyangcode.infinitechat.offlinedatastoreservice.service.UserSessionService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @ClassName UserSessionServiceImpl
 * @Description
 * @Author XiaoLuo
 * @Date 2025/8/15 21:30
 */
@Service
public class UserSessionServiceImpl extends ServiceImpl<UserSessionMapper, UserSession> implements UserSessionService {

    @Override
    public Set<Long> findSessionIdByUserId(Long userId) {
        QueryWrapper<UserSession> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);
        List<UserSession> userSessions = this.baseMapper.selectList(queryWrapper);
        return userSessions.stream().map(UserSession::getSessionId).collect(Collectors.toSet());
    }
}

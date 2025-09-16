package com.shanyangcode.infinitechat.momentservice.service.serviceImpl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shanyangcode.infinitechat.momentservice.model.Friend;
import com.shanyangcode.infinitechat.momentservice.service.FriendService;
import com.shanyangcode.infinitechat.momentservice.mapper.FriendMapper;
import org.springframework.stereotype.Service;


import java.util.List;
import java.util.stream.Collectors;

/**
* @author 雒勇涛
* @description 针对表【friend(联系人表)】的数据库操作Service实现
* @createDate 2025-09-01 17:03:17
*/
@Service
public class FriendServiceImpl extends ServiceImpl<FriendMapper, Friend> implements FriendService{

    @Override
    public List<Long> getFriendIds(Long userId) {
        QueryWrapper<Friend> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id",userId);
        List<Friend> friends = this.list(queryWrapper);
        return friends.stream().map(Friend::getFriendId).collect(Collectors.toList());
    }
}





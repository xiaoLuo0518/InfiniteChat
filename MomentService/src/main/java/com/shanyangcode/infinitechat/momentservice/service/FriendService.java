package com.shanyangcode.infinitechat.momentservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shanyangcode.infinitechat.momentservice.model.Friend;

import java.util.List;

/**
 * @author 雒勇涛
 * @description 针对表【friend(联系人表)】的数据库操作Service
 * @createDate 2025-09-01 17:03:17
 */
public interface FriendService extends IService<Friend> {
    List<Long> getFriendIds(Long userId);
}

package com.shanyangcode.infinitechat.contactservice.service;

import com.shanyangcode.infinitechat.contactservice.data.createGroup.CreateGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.createGroup.CreateGroupResponse;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupResponse;
import com.shanyangcode.infinitechat.contactservice.model.Session;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.validation.Valid;

/**
 * @author 雒勇涛
 * @description 针对表【session(会话表)】的数据库操作Service
 * @createDate 2025-09-12 10:29:52
 */
public interface SessionService extends IService<Session> {
    CreateGroupResponse createGroup(CreateGroupRequest request);


}

package com.shanyangcode.infinitechat.contactservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailRequest;
import com.shanyangcode.infinitechat.contactservice.data.getGroupDetail.GetGroupDetailResponse;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupRequest;
import com.shanyangcode.infinitechat.contactservice.data.inviteGroup.InviteGroupResponse;
import com.shanyangcode.infinitechat.contactservice.model.UserSession;

import javax.validation.Valid;

public interface GroupService extends IService<UserSession> {
    InviteGroupResponse inviteGroup(@Valid InviteGroupRequest request);


    //获取群聊成员
    GetGroupDetailResponse getGroupDetail(@Valid GetGroupDetailRequest request);

}

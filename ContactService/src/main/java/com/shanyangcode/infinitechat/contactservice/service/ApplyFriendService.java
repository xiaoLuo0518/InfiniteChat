package com.shanyangcode.infinitechat.contactservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.AddFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.addFriend.AddFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.getApply.ApplyListRequest;
import com.shanyangcode.infinitechat.contactservice.data.getApply.ApplyListResponse;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyRequest;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyResponse;
import com.shanyangcode.infinitechat.contactservice.model.ApplyFriend;

import javax.validation.Valid;

public interface ApplyFriendService extends IService<ApplyFriend> {
    AddFriendResponse addFriend(String userUuid, String receiveUserUuid, AddFriendRequest request) throws Exception;

    //获取好友申请列表
    ApplyListResponse getApplyList(@Valid ApplyListRequest applyListRequest);

    //处理好友申请
    ModifyApplyResponse modifyApply(ModifyApplyRequest modifyApplyRequest);
}

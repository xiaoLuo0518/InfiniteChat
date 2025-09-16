package com.shanyangcode.infinitechat.contactservice.service;

import com.shanyangcode.infinitechat.contactservice.data.blockFriend.BlockFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.blockFriend.BlockFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.deleteFriend.DeleteFriendRequest;
import com.shanyangcode.infinitechat.contactservice.data.deleteFriend.DeleteFriendResponse;
import com.shanyangcode.infinitechat.contactservice.data.friendDetail.FriendDetailRequest;
import com.shanyangcode.infinitechat.contactservice.data.friendDetail.FriendDetailResponse;
import com.shanyangcode.infinitechat.contactservice.data.modifyApply.ModifyApplyResponse;
import com.shanyangcode.infinitechat.contactservice.model.Friend;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.validation.Valid;

/**
* @author 雒勇涛
* @description 针对表【friend(联系人表)】的数据库操作Service
* @createDate 2025-09-09 20:28:36
*/
public interface FriendService extends IService<Friend> {
    DeleteFriendResponse deleteFriend(DeleteFriendRequest request);

    BlockFriendResponse blockFriend(BlockFriendRequest request);

    ModifyApplyResponse addFriend(Long applyFriendId);

    FriendDetailResponse getFriendDetails(FriendDetailRequest request);
}
